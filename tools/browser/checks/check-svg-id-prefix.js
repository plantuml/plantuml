'use strict';
// Functional check that `!option svgIdPrefix` works in the PlantUML browser (TeaVM) engine,
// the way it works in the Java build (issue #3046).
//
// usage: node check-svg-id-prefix.js target=<dir-or-js>
//   target   a directory containing plantuml.js (viz-global.js is served from there too
//            when present), or a path to the engine .js file itself
//
// Ids like ent0002, lnk3 or part1-head restart in every diagram, so two diagrams inlined in
// one HTML page share ids. The option prefixes every element id and every reference to one
// (data-entity-1, data-entity-2, data-entity-uid), so that a reference keeps matching what it
// points to: an element id, which the interactive scripts look up by [id="..."], or, in a
// sequence diagram, the data-entity-uid of a participant. The Java build is covered by the
// Vega tests of src/test/resources/vega/nonreg/group3046, which also run on this engine through
// svg-vega; this check covers what those cannot: render(), which draws with SvgGraphicsJs.
// Every check runs; the exit code is non-zero if any failed.
const path = require('path');
const { createCheckReporter, isErrorImage } = require('../lib/browser-check');
const { parseTargetArg } = require('../lib/browser-cli');
const { createMountedServer, startServer } = require('../lib/browser-http');
const { createModulePageHtml, loadPlaywright, makeRenderModuleBody, maybeScriptTag, openRenderer } = require('../lib/browser-page');

const scriptName = path.basename(__filename, '.js');
const { dir, file } = parseTargetArg(process.argv, `node ${scriptName}.js target=<dir-or-js>`);
const pw = loadPlaywright();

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

const CLASS_BODY = ['class A', 'class B', 'A --> B'];
const SEQUENCE_BODY = ['participant Alice', 'Alice -> Bob : hello'];
const diagram = (head, body) => ['@startuml', ...head, ...body, '@enduml'];

const attributeValues = (svg, name) => [...svg.matchAll(new RegExp(`\\s${name}="([^"]*)"`, 'g'))].map(m => m[1]);
const idsOf = svg => attributeValues(svg, 'id');
const referencesOf = svg => ['data-entity-1', 'data-entity-2', 'data-entity-uid']
  .flatMap(name => attributeValues(svg, name));

const { check, finish } = createCheckReporter();

// Every id and every reference starts with the prefix, and every data-entity-1/2 still points
// to an entity of the same SVG: to its id, or, for a sequence participant, which has no element
// of its own but a head, a lifeline and a tail (<uid>-head, ...), to its data-entity-uid.
function expectPrefixed(label, svg, prefix) {
  const ids = idsOf(svg);
  const refs = referencesOf(svg);
  check(`${label}: renders`, isErrorImage(svg) === false && ids.length > 0, `${ids.length} id(s)`);
  const badIds = ids.filter(id => id.startsWith(prefix) === false);
  check(`${label}: every id starts with ${prefix}`, badIds.length === 0, `not prefixed: ${badIds.join(', ')}`);
  const badRefs = refs.filter(ref => ref.startsWith(prefix) === false);
  check(`${label}: every data-entity-* value starts with ${prefix}`, badRefs.length === 0,
    `not prefixed: ${badRefs.join(', ')}`);
  const participantParts = [...svg.matchAll(/<g\s[^>]*>/g)].map(m => m[0])
    .filter(tag => /\sclass="participant[\s"-]/.test(tag))
    .map(tag => ({ uid: attributeValues(tag, 'data-entity-uid')[0], id: attributeValues(tag, 'id')[0] }));
  const isParticipant = ref => participantParts.some(part =>
    part.uid === ref && ['-head', '-lifeline', '-tail'].some(suffix => part.id === ref + suffix));
  const links = attributeValues(svg, 'data-entity-1').concat(attributeValues(svg, 'data-entity-2'));
  const dangling = links.filter(ref => ids.includes(ref) === false && isParticipant(ref) === false);
  check(`${label}: every data-entity-1/2 points to an entity of the diagram`, dangling.length === 0,
    `dangling: ${dangling.join(', ')}`);
  return ids;
}

(async () => {
  const port = await startServer(server);
  const browser = await pw.chromium.launch({ headless: true });
  try {
    const render = await openRenderer(browser, `http://127.0.0.1:${port}/index.html`, { trackErrors: false }, {
      timeoutMs: 60000,
      maxTextLength: 120,
    });
    const renderSvg = async lines => {
      const r = await render(lines, {});
      if (r.err || !r.svg)
        throw new Error('render produced no svg: ' + r.err);
      return r.svg;
    };

    console.log(`engine : ${path.join(dir, file)}\n`);

    // 1. Without the option, the ids stay as they are: the option is off by default.
    const control = await renderSvg(diagram([], CLASS_BODY));
    const controlIds = idsOf(control);
    check('without the option, the class diagram has entity ids', controlIds.some(id => /^ent\d+$/.test(id)),
      `ids: ${controlIds.join(', ')}`);
    check('without the option, no id is prefixed', controlIds.every(id => id.includes('fig1-') === false),
      `ids: ${controlIds.join(', ')}`);

    // 2. A literal prefix, on a class diagram (entities and links).
    const literal = expectPrefixed('class diagram, `svgIdPrefix fig1`',
      await renderSvg(diagram(['!option svgIdPrefix fig1'], CLASS_BODY)), 'fig1-');
    check('class diagram, `svgIdPrefix fig1`: the ids are the same as without the option, prefixed',
      JSON.stringify(literal) === JSON.stringify(controlIds.map(id => 'fig1-' + id)),
      `without: ${controlIds.join(', ')}; with: ${literal.join(', ')}`);

    // 3. The value is a preprocessor expression, on a sequence diagram (participants, messages).
    const sequence = expectPrefixed('sequence diagram, `svgIdPrefix "fig" + $n`',
      await renderSvg(diagram(['!$n = 3', '!option svgIdPrefix "fig" + $n'], SEQUENCE_BODY)), 'fig3-');
    check('sequence diagram: the participant ids are prefixed', sequence.some(id => /^fig3-part\d+/.test(id)),
      `ids: ${sequence.join(', ')}`);

    // 4. A value that is not an XML name is turned into one.
    expectPrefixed('`svgIdPrefix "2 my/fig"` becomes a valid XML name',
      await renderSvg(diagram(['!option svgIdPrefix "2 my/fig"'], CLASS_BODY)), '_2_my_fig-');

    // 5. Without a value, the prefix comes from the diagram seed: the same source gives the
    //    same prefix, another source another one.
    const autoIds = await renderSvg(diagram(['!option svgIdPrefix'], CLASS_BODY)).then(idsOf);
    const autoPrefix = ((autoIds[0] || '').match(/^d[0-9a-z]+-/) || [])[0];
    check('bare `svgIdPrefix`: the prefix is derived from the seed', autoPrefix !== undefined,
      `first id: ${autoIds[0]}`);
    if (autoPrefix !== undefined) {
      expectPrefixed('bare `svgIdPrefix`', await renderSvg(diagram(['!option svgIdPrefix'], CLASS_BODY)), autoPrefix);
      const otherIds = await renderSvg(diagram(['!option svgIdPrefix'], CLASS_BODY.concat('class C'))).then(idsOf);
      check('bare `svgIdPrefix`: another source gives another prefix',
        otherIds.length > 0 && otherIds.every(id => id.startsWith(autoPrefix) === false),
        `prefix ${autoPrefix}, ids of the other diagram: ${otherIds.join(', ')}`);
    }
  } finally {
    await browser.close();
    server.close();
  }

  finish(scriptName, { leadingBlankLine: true });
})().catch(e => { console.error(e); process.exit(1); });
