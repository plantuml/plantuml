'use strict';
// Hosts the PlantUML browser engine (JS or Wasm GC) in headless Chromium and renders the
// diagrams that run_vega_js.py sends it, one JSON object per line on stdin:
//
//   {"id": 1, "lines": ["@startuml", ...], "dir": "/abs/folder/of/the/test",
//    "options": {"format": "svg-vega", "smetana": true, "dark": false, "decimal": 3}}
//
// and answers one JSON object per line on stdout:
//
//   {"id": 1, "ok": true, "result": "..."}      the string given by renderToString
//   {"id": 1, "ok": false, "error": "..."}      the error message
//
// usage: node engine-host.js dir=<targets/plantuml-js/build/generated/teavm/js> [engine=js|wasm] [timeout=<ms>]
//
// The engine is the one users get: plantuml.js (or plantuml-wasm.js), with the stdlib bundles,
// themes.js, sprites.js... fetched over http from the same folder as on a real page. The files a
// test includes (!include foo.puml) are given by PLANTUML_FILE_LOADER, which reads them from the
// folder of the test. Nothing but the protocol is written to stdout; the console of the page goes
// to stderr.
const fs = require('fs');
const path = require('path');
const readline = require('readline');
const { createMountedServer, startServer } = require('../lib/browser-http');
const { loadPlaywright } = require('../lib/browser-page');

const args = Object.fromEntries(process.argv.slice(2).map(a => {
  const i = a.indexOf('=');
  return i < 0 ? [a, 'true'] : [a.slice(0, i), a.slice(i + 1)];
}));
const dir = path.resolve(args.dir || path.join(__dirname, '..', '..', 'targets', 'plantuml-js', 'build', 'generated', 'teavm', 'js'));
const engine = args.engine || 'js';
const timeoutMs = parseInt(args.timeout || '60000', 10);
const moduleFile = engine === 'wasm' ? 'plantuml-wasm.js' : 'plantuml.js';

if (!fs.existsSync(path.join(dir, moduleFile))) {
  process.stderr.write(`${moduleFile} not found in ${dir}` + (engine === 'wasm'
    ? ' (build it with: gradle :plantuml-js:wasmBuild)\n' : ' (build it with: gradle :plantuml-js:jsBuild)\n'));
  process.exit(2);
}

// The page: imports the engine, exposes window.__vega(lines, options) as a promise, and
// gives the included files from the folder of the current test.
const pageHtml = `<!doctype html><html><head><meta charset="utf-8">
<script src="/viz-global.js"></script></head><body>
<script type="module">
import * as engine from '/${moduleFile}';
globalThis.PLANTUML_FILE_LOADER = function (p, from, onOk, onErr) {
  window.__readIncluded(p, from || null, window.__vegaDir).then(r => {
    if (r && r.ok) onOk(r.id, r.text); else onErr((r && r.error) || ('cannot read ' + p));
  }, e => onErr(String(e)));
};
window.__vega = (lines, options) => new Promise(resolve => {
  try {
    engine.renderToString(lines, s => resolve({ ok: true, result: s }),
      e => resolve({ ok: false, error: String(e) }), options);
  } catch (e) {
    resolve({ ok: false, error: String(e && e.message || e) });
  }
});
${engine === 'wasm' ? 'await engine.ready();' : ''}
window.__ready = 1;
</script></body></html>`;

const server = createMountedServer({
  routes: { '/vega-host.html': { contentType: 'text/html', body: pageHtml } },
  mounts: [
    { prefix: '/', dir },
    // the Wasm GC module, streamed by the runtime: it needs its own content type
    { prefix: '/', dir, contentType: 'application/wasm', allowFile: p => /\.wasm$/i.test(p) },
  ],
});

function readIncluded(p, from, testDir) {
  // A relative name is resolved against the file that includes it, or the folder of the test
  const base = from ? path.dirname(from) : testDir;
  const full = path.resolve(base || '.', p);
  try {
    return { ok: true, id: full, text: fs.readFileSync(full, 'utf8') };
  } catch (e) {
    return { ok: false, error: `cannot read ${full}` };
  }
}

function send(obj) {
  process.stdout.write(JSON.stringify(obj) + '\n');
}

(async () => {
  const pw = loadPlaywright();
  const port = await startServer(server);
  const browser = await pw.chromium.launch({ headless: true });
  const page = await browser.newPage();
  page.on('console', m => process.stderr.write(`[page ${m.type()}] ${m.text()}\n`));
  page.on('pageerror', e => process.stderr.write(`[page error] ${e && e.message || e}\n`));
  await page.exposeFunction('__readIncluded', readIncluded);
  await page.goto(`http://127.0.0.1:${port}/vega-host.html`);
  await page.waitForFunction('window.__ready === 1', null, { timeout: 120000 });
  send({ ready: true, engine, dir });

  const rl = readline.createInterface({ input: process.stdin, crlfDelay: Infinity });
  // One request at a time: the engine renders in order anyway, and an answer must not
  // be mixed up with the console output of the next request.
  for await (const line of rl) {
    if (!line.trim())
      continue;
    let request;
    try {
      request = JSON.parse(line);
    } catch (e) {
      send({ id: null, ok: false, error: 'bad request: ' + e.message });
      continue;
    }
    try {
      await page.evaluate(d => { window.__vegaDir = d; }, request.dir || null);
      const answer = await Promise.race([
        page.evaluate(([l, o]) => window.__vega(l, o), [request.lines, request.options || {}]),
        new Promise(resolve => setTimeout(() => resolve({ ok: false, timeout: true,
          error: `no answer after ${timeoutMs} ms` }), timeoutMs)),
      ]);
      send(Object.assign({ id: request.id }, answer));
      if (answer.timeout) {
        // The engine may be stuck on this diagram: start again on a fresh page
        await page.goto(`http://127.0.0.1:${port}/vega-host.html`);
        await page.waitForFunction('window.__ready === 1', null, { timeout: 120000 });
      }
    } catch (e) {
      send({ id: request.id, ok: false, error: String(e && e.message || e) });
    }
  }
  await browser.close();
  server.close();
})().catch(e => {
  process.stderr.write(String(e && e.stack || e) + '\n');
  process.exit(1);
});
