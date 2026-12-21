'use strict';
// Functional check that the built-in sprites (the ArchiMate icons) work in the PlantUML browser
// (TeaVM) engine.
//
// usage: node check-sprites.js target=<dir-or-js>
//   target   a directory containing plantuml.js (viz-global.js and sprites.js are served from
//            there too), or a path to the engine .js file itself
//
// The browser build has no classpath: SpriteImage.fromInternal reads the SVG sprites from
// sprites.js (written by SpritesJsGenerator), fetched on demand. Without it, an ArchiMate element
// shows its stereotype text («business-actor») instead of its icon, as it did before sprites.js
// existed. Every check runs; the exit code is non-zero if any failed.
//
// The diagrams use the native `archimate` command, which the stdlib macros (Business_Actor...)
// expand to, so that no stdlib bundle is needed: the npm package, which this check also runs on,
// does not ship them.
const fs = require('fs');
const path = require('path');
const { createCheckReporter, isErrorImage } = require('../lib/browser-check');
const { parseTargetArg } = require('../lib/browser-cli');
const { createMountedServer, startServer } = require('../lib/browser-http');
const { createModulePageHtml, loadPlaywright, makeRenderModuleBody, maybeScriptTag, openRenderer } = require('../lib/browser-page');

const scriptName = path.basename(__filename, '.js');
const { dir, file } = parseTargetArg(process.argv, `node ${scriptName}.js target=<dir-or-js>`);
const pw = loadPlaywright();

if (!fs.existsSync(path.join(dir, 'sprites.js'))) {
  console.error('sprites.js not found next to the engine in ' + dir);
  console.error('It is produced by SpritesJsGenerator and copied by the :plantuml-js:jsBuild and npmPackage tasks.');
  process.exit(2);
}

const pageHtml = createModulePageHtml({
  modulePath: `/${file}`,
  bodyHtml: maybeScriptTag(dir, 'viz-global.js', '/viz-global.js'),
  moduleBody: makeRenderModuleBody({ maxSvgSize: 98304 }),
});

const server = createMountedServer({
  routes: {
    '/index.html': { contentType: 'text/html', body: pageHtml },
  },
  mounts: [{ prefix: '/', dir }],
});

const { check, finish } = createCheckReporter();

// What Business_Actor(a, "Customer") and Business_Service(s, "Service") of
// <archimate/Archimate> expand to
const archimate = ['@startuml',
  'archimate #Business "Customer" <<business-actor>> as a',
  'archimate #Business "Service" <<business-service>> as s',
  's -down-> a : serves', '@enduml'];
const sprite = ['@startuml', 'rectangle "<$archimate/business-actor>" as r', '@enduml'];

// The stereotype text, as drawn when the icon is missing (guillemets or chevrons).
const showsStereotypeText = (svg, name) => new RegExp('(«|&#171;|&lt;&lt;)' + name).test(svg);
// A sprite is drawn as one or more paths: the plain element has none.
const pathCount = svg => (svg.match(/<path\b/g) || []).length;

(async () => {
  const port = await startServer(server);
  const browser = await pw.chromium.launch({ headless: true });

  async function openSpriteRenderer({ blockSpritesJs = false } = {}) {
    const consoleMessages = [];
    const renderOnPage = await openRenderer(browser, `http://127.0.0.1:${port}/index.html`, {
      trackErrors: false,
      onConsole: m => consoleMessages.push({ type: m.type(), text: m.text() }),
      beforeGoto: async page => {
        if (blockSpritesJs) await page.route('**/sprites.js', r => r.abort());
      },
    }, { timeoutMs: 60000 });
    const render = async lines => {
      const r = await renderOnPage(lines);
      if (r.err || !r.svg) throw new Error('render produced no svg: ' + r.err);
      return r.svg;
    };
    render.consoleMessages = consoleMessages;
    return render;
  }

  console.log(`engine : ${path.join(dir, file)}\n`);

  const render = await openSpriteRenderer();

  // 1. The ArchiMate stdlib: the icon replaces the stereotype text, as in the Java build.
  const svg = await render(archimate);
  check('ArchiMate diagram renders', !isErrorImage(svg));
  check('ArchiMate elements hide their stereotype text', !showsStereotypeText(svg, 'business-actor')
    && !showsStereotypeText(svg, 'business-service'), 'the stereotype is shown: the icon was not found');

  // 2. A sprite used directly by its internal name.
  const direct = await render(sprite);
  check('<$archimate/business-actor> draws the icon', pathCount(direct) > 0, 'no path in the svg');

  // 3. Without sprites.js (an engine upgraded without deploying it), the diagram still renders,
  //    with the stereotype text instead of the icon, and the missing file is reported.
  const blocked = await openSpriteRenderer({ blockSpritesJs: true });
  const fallback = await blocked(archimate);
  check('missing sprites.js still renders the ArchiMate diagram', !isErrorImage(fallback));
  check('missing sprites.js falls back to the stereotype text', showsStereotypeText(fallback, 'business-actor'));
  check('missing sprites.js is reported on the console',
    blocked.consoleMessages.some(m => /sprites\.js/.test(m.text)));

  await browser.close();
  server.close();
  finish(scriptName, { leadingBlankLine: true });
})().catch(e => {
  console.error(e);
  process.exit(1);
});
