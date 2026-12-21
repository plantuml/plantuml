'use strict';
// Functional check for the message handling of the web-worker GitHub integration
// demo, targets/plantuml-js/web/github-integration-web-worker-poc.html.
//
// usage: node check-github-integration-worker-poc.js target=<dir-or-js>
//   target   a directory containing plantuml.js and viz-global.js, or a path to
//            the engine .js file itself (viz-global.js must sit next to it)
//
// The page under test is always the one in the source tree; only the engine
// comes from target. Requests to any other origin (the page links web fonts)
// are aborted, so the check needs no network.
//
// The page renders each diagram in a hidden srcdoc iframe and receives the SVG
// back through postMessage. Another window holding a reference to the page (its
// opener here) must not be able to get its own markup displayed, either:
//
// - by posting a forged {requestId, svg} reply to the page: the page only
//   accepts replies from the iframe it created for that render;
// - by posting forged {lines, requestId} into a worker iframe through
//   frames[i]: the iframe only accepts render requests from its parent.
//
// The opener keeps posting both from the moment the page opens. The page builds
// requestId from Date.now(), which is frozen in the top frame only, so a forged
// reply carries the exact id a real one does, while the engine, inside the
// iframes, keeps the real clock. Two probes prove that forgeries reached every
// render's listener and every worker iframe while its guard was in place, so a
// pass cannot come from bad timing.
//
// The highlighted code sample on the page is the part people copy, so it must
// show both source checks, and no '*' target origin may appear in the page's
// scripts or in its sample. The scripts are read from the DOM, and both of the
// page's postMessage calls must be in them, so the scan cannot pass on nothing.
const fs = require('fs');
const path = require('path');
const { createCheckReporter } = require('../lib/browser-check');
const { parseTargetArg } = require('../lib/browser-cli');
const { createMountedServer, startServer } = require('../lib/browser-http');
const { loadPlaywright } = require('../lib/browser-page');

const scriptName = path.basename(__filename, '.js');
const { dir, file } = parseTargetArg(process.argv, `node ${scriptName}.js target=<dir-or-js>`);
const pw = loadPlaywright();

const PAGE_FILE = path.join(__dirname, '..', '..', '..', 'targets', 'plantuml-js', 'web',
  'github-integration-web-worker-poc.html');
const PAGE_PATH = '/poc.html';
const OPENER_PATH = '/opener.html';
const ENGINE_PREFIX = '/engine';
const VIZ_FILE = 'viz-global.js';
const FROZEN_NOW = 1700000000000;
// The page's diagrams, in render order, each with a label the engine draws.
const TARGETS = [{ id: 'diagram-1', label: 'Auth API' }, { id: 'diagram-2', label: 'Load Balancer' }];
// requestId as renderInWorker builds it: 'puml-' + targetId + '-' + Date.now()
const REPLY_IDS = TARGETS.map(t => `puml-${t.id}-${FROZEN_NOW}`);
const STAT_TOTAL_ID = 'stat-total';
const SAMPLE_SELECTOR = '.impl-code pre';
const SAMPLE_SOURCE_CHECKS = ['event.source !== window.parent', 'e.source !== iframe.contentWindow'];
// The page builds the iframe's code in single-quoted strings, where a quote may
// be escaped, so a backslash is allowed before either quote.
const WILDCARD_ORIGIN = /\\?['"`]\*\\?['"`]/;
const RECORDER_ATTR = 'data-check-recorder';
// The page's two postMessage calls, the reply built into the iframe's code and
// the request: the scan only means something if both are in the text scanned.
const POST_CALL_SITES = ['window.parent.postMessage(', 'iframe.contentWindow.postMessage('];
const WORKER_ENGINE_PATH = '/plantuml.js';
const SVG_TAG = '<svg';
const FORGED_REQUEST_ID = 'forged-request';
const FORGED_LABEL = 'ForgedByOpener';
const FORGED_SVG_ID = 'forged-reply';
const FORGED_LINES = ['@startuml', `${FORGED_LABEL} -> Bob : forged`, '@enduml'];
const FORGED_SVG = `<svg id="${FORGED_SVG_ID}"><text>${FORGED_LABEL}</text></svg>`;
const ATTACK_PERIOD_MS = 5;
const MAX_RECORDED_ERRORS = 10;
const RENDER_TIMEOUT_MS = 120000;
const PREVIEW_CHARS = 120;
const SNIPPET_CHARS = 40;

// Runs at the top of the page's <head>, before the page's own scripts. It
// freezes Date.now() and sorts every message before the page's listeners see it.
// The page registers both renders' listeners in the one synchronous script that
// declares pendingRenders, and removes each once that render's real reply is
// accepted: a forged reply seen in between met that render's source check.
const RECORDER_SCRIPT = `<script ${RECORDER_ATTR}>(() => {
Date.now = () => ${FROZEN_NOW};
const probe = window.__probe = { forgedReplies: 0, armed: {}, realIds: [], forgedRequests: {},
  workerAnswers: 0, answerIds: [] };
window.addEventListener('message', e => {
  const data = e.data || {};
  const svg = String(data.svg || '');
  if (svg.includes(${JSON.stringify(FORGED_SVG_ID)})) {
    probe.forgedReplies++;
    if (typeof window.pendingRenders === 'number' && probe.realIds.includes(data.requestId) === false)
      probe.armed[data.requestId] = (probe.armed[data.requestId] || 0) + 1;
  } else if (data.requestId === ${JSON.stringify(FORGED_REQUEST_ID)} || svg.includes(${JSON.stringify(FORGED_LABEL)})) {
    // Only a worker iframe can send this: the opener posts nothing else here.
    probe.workerAnswers++;
    if (probe.answerIds.length < ${MAX_RECORDED_ERRORS})
      probe.answerIds.push(String(data.requestId));
  } else if ([...document.querySelectorAll('iframe')].some(f => f.contentWindow === e.source)
      && probe.realIds.includes(data.requestId) === false) {
    probe.realIds.push(data.requestId);
  }
}, true);
})();</script>`;

// Served to the worker iframes as ./plantuml.js. The page's module imports it,
// so this body runs first and the page's module body right after it, in the
// same job (the engine has no top-level await): a forged request counted here
// also reached the iframe's own listener. Counts are keyed by the requestId of
// the iframe's real request, so every iframe must be shown to be exercised.
const ENGINE_WRAPPER = `let realId = null, forged = 0;
window.addEventListener('message', e => {
  const data = e.data || {};
  if (e.source === window.parent)
    realId = data.requestId;
  else if (data.requestId === ${JSON.stringify(FORGED_REQUEST_ID)})
    forged++;
  if (realId !== null)
    window.parent.__probe.forgedRequests[realId] = forged;
}, true);
export * from ${JSON.stringify(`${ENGINE_PREFIX}/${encodeURIComponent(file)}`)};
`;

const OPENER_HTML = `<!doctype html><html><body><script>
window.__stats = { ticks: 0, requests: 0, errors: [] };
// Keeps posting forged replies to the page and forged render requests into its
// worker iframes, from the first moment the page exists until __stop().
window.__attack = opts => {
  const w = window.open(opts.url);
  const timer = setInterval(() => {
    try {
      opts.replyIds.forEach(id => w.postMessage({ requestId: id, svg: opts.forgedSvg }, '*'));
      window.__stats.ticks++;
      for (let i = 0; i < w.frames.length; i++) {
        w.frames[i].postMessage({ lines: opts.forgedLines, requestId: opts.requestId, dark: false }, '*');
        window.__stats.requests++;
      }
    } catch (e) {
      if (window.__stats.errors.length < ${MAX_RECORDED_ERRORS})
        window.__stats.errors.push(String(e && e.message || e));
    }
  }, opts.periodMs);
  window.__stop = () => clearInterval(timer);
};
</script></body></html>`;

const { check, finish } = createCheckReporter();

function requireEngineFiles() {
  for (const name of [file, VIZ_FILE])
    if (fs.existsSync(path.join(dir, name)) === false) {
      console.error(`${name} not found in ${dir}`);
      process.exit(2);
    }
}

function instrumentedPage(html) {
  const head = /<head[^>]*>/i;
  if (head.test(html) === false)
    throw new Error(`no <head> in ${PAGE_FILE}`);
  return html.replace(head, tag => tag + RECORDER_SCRIPT);
}

function createServer(pageHtml) {
  return createMountedServer({
    routes: {
      [PAGE_PATH]: { contentType: 'text/html', body: instrumentedPage(pageHtml) },
      [OPENER_PATH]: { contentType: 'text/html', body: OPENER_HTML },
      [WORKER_ENGINE_PATH]: { contentType: 'application/javascript', body: ENGINE_WRAPPER },
    },
    mounts: [{ prefix: ENGINE_PREFIX, dir }, { prefix: '/', dir }],
  });
}

async function openContext(browser, origin) {
  const context = await browser.newContext();
  await context.route(url => url.origin !== origin, route => route.abort());
  const log = { pageErrors: [], consoleErrors: [], badResponses: [] };
  const local = url => url.startsWith(origin + '/');
  context.on('page', p => {
    p.on('pageerror', err => log.pageErrors.push(String(err && err.stack || err).split('\n').slice(0, 2).join(' ')));
    p.on('console', msg => { if (msg.type() === 'error') log.consoleErrors.push(msg.text()); });
    p.on('response', r => { if (r.status() >= 400) log.badResponses.push(`${r.status()} ${r.url()}`); });
    p.on('requestfailed', r => { if (local(r.url())) log.badResponses.push(`failed ${r.url()}`); });
  });
  return { context, log };
}

async function waitForRenders(page) {
  try {
    await page.waitForFunction(id => /\d+ ms/.test((document.getElementById(id) || {}).textContent || ''),
      STAT_TOTAL_ID, { timeout: RENDER_TIMEOUT_MS, polling: 200 });
    return null;
  } catch (e) {
    if (e instanceof pw.errors.TimeoutError)
      return String(e.message).split('\n')[0];
    throw e;
  }
}

function collectState(page) {
  return page.evaluate(a => ({
    targets: a.ids.map(id => { const el = document.getElementById(id); return el ? el.innerHTML : null; }),
    statTotal: (document.getElementById(a.statId) || {}).textContent,
    probe: window.__probe,
    samples: [...document.querySelectorAll(a.selector)].map(pre => pre.textContent),
    // The page's script elements in the live DOM, the recorder excluded. Code
    // loaded by src, or removed during the run, is not scanned: the call-site
    // check fails if either postMessage call moves out of the text scanned.
    scripts: [...document.querySelectorAll(`script:not([${a.recorderAttr}])`)].map(el => el.textContent),
  }), { ids: TARGETS.map(t => t.id), statId: STAT_TOTAL_ID, selector: SAMPLE_SELECTOR,
    recorderAttr: RECORDER_ATTR });
}

async function runAttack(browser, origin) {
  const { context, log } = await openContext(browser, origin);
  const opener = await context.newPage();
  await opener.goto(origin + OPENER_PATH);
  const [page] = await Promise.all([
    context.waitForEvent('page', { timeout: RENDER_TIMEOUT_MS }),
    opener.evaluate(opts => window.__attack(opts), { url: PAGE_PATH, replyIds: REPLY_IDS, forgedLines: FORGED_LINES,
      forgedSvg: FORGED_SVG, requestId: FORGED_REQUEST_ID, periodMs: ATTACK_PERIOD_MS }),
  ]);
  const timeout = await waitForRenders(page);
  await opener.evaluate(() => window.__stop());
  const stats = await opener.evaluate(() => window.__stats);
  return { stats, state: await collectState(page), timeout, log };
}

function describeTargets(targets) {
  return targets.map((html, i) => {
    if (html === null)
      return `${TARGETS[i].id}: missing`;
    return `${TARGETS[i].id}: svg=${html.includes(SVG_TAG)} label=${html.includes(TARGETS[i].label)}`
      + ` forged=${html.includes(FORGED_LABEL)} "${html.slice(0, PREVIEW_CHARS)}"`;
  }).join(' | ');
}

function reportAttack({ stats, state: { probe } }) {
  check('the opener attacked without errors', stats.errors.length === 0 && stats.ticks > 0,
    `ticks=${stats.ticks}, errors: ${stats.errors.join(' | ')}`);
  check('forged replies reached every render while the page waited for its real reply',
    REPLY_IDS.every(id => probe.armed[id] > 0),
    `${probe.forgedReplies} forged replies received; while waiting, per render: ${JSON.stringify(probe.armed)}`);
  check('forged render requests reached every worker iframe while it was listening',
    REPLY_IDS.every(id => probe.forgedRequests[id] > 0),
    `${stats.requests} posted; delivered, per iframe: ${JSON.stringify(probe.forgedRequests)}`);
  check('the forged replies carry the requestId of the real ones, one per diagram',
    probe.realIds.length === REPLY_IDS.length && REPLY_IDS.every(id => probe.realIds.includes(id)),
    `expected ${JSON.stringify(REPLY_IDS)}, real replies ${JSON.stringify(probe.realIds)}`);
}

function reportRendering({ state, timeout, log }) {
  check('every render is answered (the total render time is shown)', timeout === null,
    `${timeout}; ${STAT_TOTAL_ID}="${state.statTotal}"; failed requests: ${log.badResponses.join(', ')};`
      + ` console errors: ${log.consoleErrors.join(' | ')}`);
  TARGETS.forEach((t, i) => {
    const html = state.targets[i] || '';
    check(`${t.id} is drawn by the engine`, html.includes(SVG_TAG) && html.includes(t.label),
      describeTargets(state.targets));
  });
}

function reportForgery({ state }) {
  check('a forged reply posted to the page by another window is not displayed',
    state.targets.every(html => html === null || html.includes(FORGED_SVG_ID) === false),
    describeTargets(state.targets));
  check('no worker iframe answers a render request posted into it by another window',
    state.probe.workerAnswers === 0,
    `${state.probe.workerAnswers} answer(s), requestId: ${state.probe.answerIds.join(', ')}`);
  check('no diagram rendered from forged lines is displayed',
    state.targets.every(html => html === null || html.includes(FORGED_LABEL) === false),
    describeTargets(state.targets));
}

function findWildcard(scripts, samples) {
  const places = scripts.map((text, i) => [`script ${i + 1}`, text])
    .concat(samples.map((text, i) => [`sample ${i + 1}`, text]));
  for (const [where, text] of places) {
    const m = text.match(WILDCARD_ORIGIN);
    if (m)
      return `${where}: ...${text.slice(Math.max(0, m.index - SNIPPET_CHARS), m.index + SNIPPET_CHARS)}...`
        .replace(/\s+/g, ' ');
  }
  return null;
}

function reportPage({ state, log }) {
  const sample = state.samples.join('\n').replace(/\s+/g, ' ');
  for (const needle of SAMPLE_SOURCE_CHECKS)
    check(`the highlighted sample checks the sender: ${needle}`, sample.includes(needle),
      `missing in ${state.samples.length} sample block(s) matching ${SAMPLE_SELECTOR}`);
  const unscanned = POST_CALL_SITES.filter(call => state.scripts.some(text => text.includes(call)) === false);
  check("the page's postMessage calls are among the scripts scanned", unscanned.length === 0,
    `not found in ${state.scripts.length} script(s): ${unscanned.join(', ')}`);
  const wildcard = findWildcard(state.scripts, state.samples);
  check("no '*' target origin in the page's scripts or its sample", wildcard === null, wildcard);
  check('every request to the test server succeeds', log.badResponses.length === 0, log.badResponses.join(', '));
  check('no unhandled page errors', log.pageErrors.length === 0, log.pageErrors.join(' | '));
}

(async () => {
  requireEngineFiles();
  const pageHtml = fs.readFileSync(PAGE_FILE, 'utf8');
  const server = createServer(pageHtml);
  const port = await startServer(server);
  const browser = await pw.chromium.launch({ headless: true });
  try {
    const run = await runAttack(browser, `http://127.0.0.1:${port}`);
    reportAttack(run);
    reportRendering(run);
    reportForgery(run);
    reportPage(run);
  } finally {
    // A failing close must not hide the outcome or the error of the run itself.
    await browser.close().catch(e => console.error('browser.close failed:', e));
    server.close();
  }
  finish(scriptName, { uppercase: true });
})().catch(e => { console.error(e); process.exit(2); });
