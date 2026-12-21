# GitHub Integration — Proof of Concept

This document describes how GitHub could integrate the PlantUML JavaScript engine
to render ` ```plantuml ` fenced code blocks directly in Markdown previews,
READMEs, issues, and pull requests — with **zero server-side dependencies**.

## Quick Start

Two live demos, no setup required:

- **https://plantuml.github.io/plantuml/js-plantuml/github-integration-poc.html**
  — basic variant: renders diagrams sequentially in the main thread.
- **https://plantuml.github.io/plantuml/js-plantuml/github-integration-web-worker-poc.html**
  — worker variant: renders each diagram in its own hidden iframe, in parallel,
  without blocking the main thread. See [Sequential vs. worker rendering](#sequential-vs-worker-rendering)
  below.

To run them locally instead, open `github-integration-poc.html` or
`github-integration-web-worker-poc.html` in a browser from the folder that holds
`plantuml.js` and `viz-global.js`: this one, in a package or a zip, or
`targets/plantuml-js/build/generated/teavm/js/` after `gradlew :plantuml-js:jsBuild`
in the PlantUML repository. The example diagrams are then rendered live by the
real TeaVM-compiled engine.

## PlantUML JS API

The entire public surface is two exported functions:

| Call | Purpose |
|------|---------|
| `import { render, renderToString } from './plantuml.js'` | Import the API from the ES2015 module. |
| `render(lines, targetId)` | Render a diagram into the DOM element with the given `id`. `lines` is an `Array<string>`. |
| `render(lines, targetId, { dark: true })` | Same, but produces a dark-mode SVG. |
| `renderToString(lines, onSuccess, onError)` | Render and deliver the SVG as a string via the `onSuccess(svg)` callback. Errors go to `onError(message)`. |
| `renderToString(lines, onSuccess, onError, { dark: true, maxSvgSize: 8192 })` | Same, with the optional fourth `options` argument (see below). |

Both functions accept the same optional `options` object as their last argument:

| Option | Default | Effect |
|--------|---------|--------|
| `dark` | `false` | Produce a dark-mode SVG. |
| `maxSvgSize` | `8192` | A diagram whose width or height exceeds this many pixels fails with an error (`onError` for `renderToString`) instead of producing a huge SVG. A larger number raises the limit, `0` disables the check. |

Pass `null` or omit `options` to get the defaults. To get a dark SVG from
`renderToString`, the fourth argument is required: `renderToString(lines, ok, err, { dark: true })`.

`plantuml.js` is an ES2015 module loaded via `<script type="module">`.
`viz-global.js` is a classic script loaded via a plain `<script>` tag and
must be present in the page before any rendering happens.
The engine starts its internal worker lazily on the first `render` /
`renderToString` call — no explicit initialization is required.

### Important: asynchronous rendering

`render()` returns immediately, but writes the SVG into the target
DOM element **asynchronously**.  This has two consequences:

1. You cannot read `targetElement.innerHTML` right after calling `render()`
   — the SVG is not there yet.
2. When rendering multiple diagrams in the same page (same JS context),
   you must **serialize** `render()` calls: wait for the first SVG to appear
   in the DOM before starting the next one.  The engine keeps only the latest
   waiting `render()` request (that is what a user typing needs), and will
   silently overwrite the previous one otherwise.

If you need the SVG as a string instead of a DOM element, use
`renderToString(lines, onSuccess, onError)` — the callback receives the
fully-formed SVG once rendering completes.  Unlike `render()`, nothing is
overwritten: calls may overlap, each one is queued, and exactly one of its two
callbacks is called, once, in the order of the calls.  A host that renders
several diagrams at the same time (a note with many code blocks, say) can call
`renderToString` for each one without waiting.  If it only wants the latest
result while the user types, it has to ignore the older ones itself, or use
`render()`.

In the iframe-per-diagram architecture described below, the serialization
issue does not apply because each iframe has its own isolated engine instance.

## Proposed GitHub Architecture

GitHub already renders Mermaid diagrams client-side using a sandboxed iframe
pattern. The same approach works for PlantUML:

```
github.com                    render.githubusercontent.com
┌──────────────────┐          ┌──────────────────────────┐
│                  │          │                          │
│ Markdown parser  │          │  plantuml.js (module)    │
│ finds ```plantuml│ ──────►  │  viz-global.js           │
│ blocks           │ postMsg  │                          │
│                  │          │  import { render }       │
│ Creates <iframe> │ ◄──────  │  render(lines, id, ...)  │
│ per diagram      │ postMsg  │                          │
│                  │  (SVG)   │  Runs in sandbox:        │
│ Inserts SVG      │          │  allow-scripts only      │
└──────────────────┘          └──────────────────────────┘
```

### 1. Sandbox side (iframe renderer)

Each iframe loads `viz-global.js` as a classic script and imports
`plantuml.js` as an ES2015 module, then listens for an incoming render
request via `postMessage`. The engine starts its worker lazily on the
first `render()` call.

Because each iframe is its own isolated context, the asynchronous nature
of `render()` is handled naturally: we use a `MutationObserver` to detect
when the SVG has been inserted, then send the result back.

```js
import { render } from './plantuml.js';

const ALLOWED_ORIGIN = 'https://github.com';

const renderTarget = document.createElement('div');
renderTarget.id = 'plantuml-output';
document.body.appendChild(renderTarget);

window.addEventListener('message', (event) => {
    if (event.origin !== ALLOWED_ORIGIN) return;

    const { type, source, requestId, options } = event.data;
    if (type !== 'PLANTUML_RENDER') return;

    const lines = source.split(/\r\n|\r|\n/);
    const dark = options?.dark ?? false;

    // Watch for the SVG to appear in the DOM
    const observer = new MutationObserver(() => {
        if (renderTarget.querySelector('svg')) {
            observer.disconnect();
            window.parent.postMessage({
                type: 'PLANTUML_RESULT',
                requestId,
                svg: renderTarget.innerHTML,
                height: renderTarget.scrollHeight
            }, event.origin);
        }
    });
    observer.observe(renderTarget, { childList: true, subtree: true });

    try {
        render(lines, 'plantuml-output', { dark });
    } catch (err) {
        observer.disconnect();
        window.parent.postMessage({
            type: 'PLANTUML_ERROR',
            requestId,
            error: err.message
        }, event.origin);
    }
});
```

### 2. Parent side (markdown scanner)

On `github.com`, a script finds all PlantUML code blocks, creates a sandboxed
iframe for each one, and sends the source text:

```js
const RENDERER_URL = 'https://render.githubusercontent.com/plantuml/frame.html';

function initPlantUMLBlocks() {
    const blocks = document.querySelectorAll('pre[lang="plantuml"]');

    blocks.forEach((block, i) => {
        const source = block.textContent;
        const requestId = `puml-${i}-${Date.now()}`;
        const dark = document.documentElement.dataset.colorMode === 'dark';

        const iframe = document.createElement('iframe');
        iframe.src = RENDERER_URL;
        iframe.sandbox = 'allow-scripts';
        iframe.style.cssText = 'border:none; width:100%; overflow:hidden;';

        iframe.addEventListener('load', () => {
            iframe.contentWindow.postMessage({
                type: 'PLANTUML_RENDER',
                source,
                requestId,
                options: { dark }
            }, new URL(RENDERER_URL).origin);
        });

        window.addEventListener('message', (e) => {
            if (e.data.requestId !== requestId) return;
            if (e.data.type === 'PLANTUML_RESULT') {
                iframe.style.height = e.data.height + 'px';
            }
        });

        block.parentElement.replaceWith(iframe);
    });
}

document.addEventListener('DOMContentLoaded', initPlantUMLBlocks);
```

## Message Protocol

### Request: `PLANTUML_RENDER`

Sent from `github.com` to the iframe.

| Field | Type | Description |
|-------|------|-------------|
| `type` | `string` | Always `"PLANTUML_RENDER"`. |
| `source` | `string` | The full PlantUML source (including `@startuml` / `@enduml`). |
| `requestId` | `string` | Unique ID to correlate request and response. |
| `options.dark` | `boolean` | If `true`, render in dark mode. |

### Response: `PLANTUML_RESULT`

Sent from the iframe back to `github.com`.

| Field | Type | Description |
|-------|------|-------------|
| `type` | `string` | `"PLANTUML_RESULT"` on success, `"PLANTUML_ERROR"` on failure. |
| `requestId` | `string` | Echoed from the request. |
| `svg` | `string` | The rendered SVG markup (success only). |
| `height` | `number` | Pixel height of the rendered output (success only). |
| `error` | `string` | Error message (error only). |

## Key Advantages for GitHub

- **Zero server cost.** No Java process, no Graphviz binary, no container.
  Everything runs in the browser.
- **Same sandbox pattern as Mermaid.** The iframe isolation model is already
  deployed and battle-tested by GitHub.
- **Tiny API surface.** Two exported functions (`render`, `renderToString`). ~40 lines of glue code total.
- **Dark mode built-in.** A single boolean option switches the rendering theme,
  which aligns with GitHub's light/dark mode toggle.
- **Self-contained.** Two JS files (`plantuml.js` + `viz-global.js`) with no
  additional dependencies.

## Standard Library and Support Scripts

`!include <C4/C4_Context>` and friends lazy-load one bundle per library
(`c4.min.js`, `azure.min.js`, ...). Themes, emoji and OpenIconic sprites are
lazy-loaded the same way (`themes.js`, `emoji.js`, `openiconic.js`). The
loader injects a script tag with a **relative** URL, which resolves against
the hosting page, so out of the box these features only work when those
files sit next to the page. Two globals, set before rendering, change that:

```html
<script>
  // Where the bundles live. One line gives a page that imports the engine
  // from a CDN the entire stdlib (and themes/emoji), fetched on demand.
  // The value is a plain URL prefix: note the trailing slash.
  window.PLANTUML_STDLIB_BASE = "https://plantuml.github.io/plantuml/js-plantuml/";
</script>
```

For production, self-host the files your diagrams use and point the base at
your own assets instead of a third-party origin.

Hosts that cannot load scripts at all set a loader callback instead:

```html
<script>
  // Deliver bundles as data (no script execution): fetch <lib>.json,
  // populate the engine's globals, call ok(). Return false to decline a
  // URL (themes.js, emoji.js, ...) and let the script tag handle it.
  window.PLANTUML_STDLIB_LOADER = function (url, ok, err) {
    if (!/\.min\.js$/.test(url)) return false;
    var lib = url.replace(/\.min\.js$/, "");
    fetch("/stdlib-json/" + lib + ".json")
      .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
      .then(function (d) {
        window.PLANTUML_STDLIB = window.PLANTUML_STDLIB || {};
        window.PLANTUML_STDLIB[lib] = d.files;
        window.PLANTUML_STDLIB_JSON = window.PLANTUML_STDLIB_JSON || {};
        window.PLANTUML_STDLIB_JSON[lib] = d.json || {};
        window.PLANTUML_STDLIB_INFO = window.PLANTUML_STDLIB_INFO || {};
        window.PLANTUML_STDLIB_INFO[lib] = d.info;
        ok();
      })
      .catch(function (e) { err(String(e)); });
  };
</script>
```

This is the path for a browser extension (store rules allow fetching remote
data but not executing remote code) and for a Web Worker (no document to
append a script tag to). With neither global set, behaviour is unchanged.
`tools/browser/checks/check-stdlib-loader.js` pins the whole contract.

## Graphviz When Bundled

Loading `viz-global.js` with a script tag defines a global `Viz`, which is what
the engine uses. A host that bundles `viz-global.js` into its own file gets no
global: the UMD attaches `Viz` to the bundle's exports. Such a host passes it
explicitly, before the first render:

```js
globalThis.PLANTUML_VIZ = Viz; // e.g. from @viz-js/viz
```

`PLANTUML_VIZ` takes precedence over a global `Viz`. Without either, diagrams
that need Graphviz fall back to the Smetana layout engine.

## Debug Logging

The engine is silent by default: it prints nothing to the console and does not
touch the host page's DOM. To get the step-by-step trace (and the timing text
that `render()` writes into the element with `id="status"`), set a global before
rendering:

```js
globalThis.PLANTUML_DEBUG = true;
```

Only the value `true` enables it. The demo pages in this directory set it.

## Local Files

A local `!include` names a file rather than a library or a URL:

```
@startuml
!include styles/common.puml
Alice -> Bob
@enduml
```

The engine has no file system, so on its own such an include fails with
"cannot include". A host that does have the files (an editor extension, a
desktop application, a documentation build) can deliver them through one
more global, set before rendering:

```html
<script>
  // path: the local file name the directive asks for, after variables are
  //       expanded and a `file!tag` selector is split off; for
  //       `!theme NAME from DIR`, DIR/puml-theme-NAME.puml. The engine does
  //       not resolve it.
  // from: null for an include written in the diagram itself, otherwise the id
  //       you gave the file that contains the include. A local theme keeps
  //       its caller's `from` for directives in its body (see below).
  // ok(id, text): the file. The id is yours to choose (here a path); the engine
  //       compares it together with the selector for the include strategies,
  //       and hands it back as `from` inside includes and includesub sections.
  //       A local theme instead keeps its caller's `from`.
  // err(message): the include fails; the message goes to the console.
  window.PLANTUML_FILE_LOADER = function (path, from, ok, err) {
    var base = from === null ? "/docs/architecture/" : from.replace(/[^/]*$/, "");
    var id = new URL(path, "file://" + base).pathname;
    if (id.indexOf("/docs/") !== 0) { err("outside /docs: " + path); return; }
    fetch("/files" + id)
      .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.text(); })
      .then(function (text) { ok(id, text); })
      .catch(function (e) { err(String(e)); });
  };
</script>
```

It covers `!include`, `!include_once`, `!include_many`, `!includesub` and
`!theme ... from` a local folder, with the same meaning as in the Java build:
a repeated `!include` of one file with the same selector is skipped,
`!include_many` includes it again, and `!include_once` reports the second
include as an error. A file that holds diagrams contributes the inside of
the one a selector chooses (`file!1`, `file!ID`), or of its first diagram.
An unmatched or invalid selector is an include error. A file with no diagram
is included whole. `!includesub file!PART` takes its `!startsub PART` sections.

The engine also passes a fifth argument, `request`, with a `kind` field:

| `request.kind` | Directive |
| --- | --- |
| `"include"` | `!include`, `!include_once`, `!include_many` |
| `"includesub"` | `!includesub FILE!PART` |
| `"theme"` | `!theme NAME from DIR` for a local folder |

A host can use this to apply resource policies or identify a failed request
without parsing PlantUML or guessing from a filename. The same file can be
requested as an include or as a theme. Existing four-parameter functions,
including the example above, may ignore this argument. A host supporting an
older engine should allow for it to be absent.

This is the kind of the immediate request: an `!include` inside a local theme
has kind `"include"`. It does not report an applied theme, a selected section
or whether a repeated include will be skipped. Always deliver the whole file;
the engine selects diagrams and sub sections and applies include strategies.

The loader may answer synchronously or later, or be an `async` function: the
rejection of the promise it returns fails the include, while a fulfilled value
delivers nothing, so the file must still come through `ok`. The first outcome
wins; a later callback or rejection is ignored. Returning `false` (strictly),
without calling either callback, declines the file, which then fails as if no
loader were set. A loader that neither calls a callback, returns `false`, nor
rejects within 60 seconds makes the include fail, with a message on the
console; a later answer is ignored. A host that performs network I/O may still
enforce a shorter timeout of its own and call `err` when it expires.

The engine never waits for the loader. It renders the diagram, notes the files
it did not have yet, asks the loader for them, and renders the diagram again
once every answer is in, as many times as the include depth requires (at most
20). A rendering that has missed a file reads on past the includes it cannot
read yet, so all the includes of one level are asked for together: a diagram
that includes 60 files side by side takes two renderings, and one that
includes a file which includes another takes three, whatever the number of
files at each level. So during one rendering the loader is called once per
file (path, `from` and kind), and it is called again at the next rendering,
which is how an edited file is seen. Nothing of a discarded rendering reaches
the page: not the drawing, not its console warnings.

Reading on has one consequence for the loader: it may be asked for a file
that the final rendering does not use. When an `!if` depends on a variable
set in a file that has not arrived yet, the first rendering takes the branch
it sees and asks for the files included there; the next rendering, with the
file in hand, takes the other branch. The extra file is asked for once, and a
failure to load it is not reported, since no delivered rendering includes it.

The loader is only asked for local names. Standard-library includes, URL
includes, `!includedef` and a `!theme` from a library or a URL keep their
existing routes, and a relative include written in a standard-library file or
in a bundled theme never reaches the loader: those files are the engine's own.
A local theme delivered by the loader may ask it for further files. Its body
keeps the `from` used to load the theme, matching the Java build's resolution
relative to the caller. For example, if the root diagram uses
`!theme custom from themes` and the theme contains `!include common.puml`,
both loader calls have `from = null`: the second path resolves next to the
diagram, not next to the theme. If a delivered file called the theme, its ID
remains `from`. In contrast, the body of `!include` or `!includesub file!PART`
uses the delivered file's ID, and the caller's context is restored afterwards.

The engine never reads anything itself: the loader decides which files may be
read, so reject what should stay out of reach (above, anything outside
`/docs/`). Without the global, a local `!include` fails as it always did, and
so does an `!includesub` of a file, which used to be dropped silently.
`tools/browser/checks/check-file-loader.js` pins the contract.

## Multiple Diagrams per Page

Each ` ```plantuml ` block gets its own iframe and its own `requestId`.
Because each iframe is a separate browsing context with its own engine
instance, multiple diagrams render independently and in parallel — there
is no need to serialize them.

## Sequential vs. worker rendering

The two PoCs above demonstrate the two ends of a trade-off, and both are
already built and running live — this isn't a "potential enhancement",
it's a working comparison:

- **`github-integration-poc.html`** (basic) — a single engine instance
  runs in one sandboxed iframe and diagrams are rendered one at a time
  (the serialization constraint from [above](#important-asynchronous-rendering)).
  Simpler, lower memory usage, but rendering N diagrams blocks on N
  sequential renders.
- **`github-integration-web-worker-poc.html`** (worker) — each diagram
  gets its **own hidden iframe**, created on demand and destroyed once
  its SVG is delivered. All iframes render in parallel, so the page never
  waits on a queue.

**Why hidden iframes and not literal `Worker` objects:** the TeaVM-compiled
engine calls `document.getElementById()` and writes SVG straight into the
DOM — real Web Workers have no DOM at all, so they cannot run it. A hidden
iframe gives each render its own DOM *and* its own JS execution context,
which is what actually decouples renders from one another and from the
main thread. It's the same trick, functionally, that a Web Worker would
be used for if the engine didn't need a DOM — hence the demo's "Web
Worker" label — but the DOM requirement is why it's implemented as an
iframe.

The worker PoC's hidden iframes use `srcdoc` and stay same-origin with the
parent page purely to demonstrate the concurrency model in a single static
file — that is a demo simplification, not a security recommendation. A
production integration should combine this pattern with the cross-origin,
`sandbox="allow-scripts"` isolation already described in
[Proposed GitHub Architecture](#proposed-github-architecture): one hidden,
cross-origin, sandboxed iframe per diagram, all rendering in parallel. The
message protocol above (`PLANTUML_RENDER` / `PLANTUML_RESULT` /
`PLANTUML_ERROR`) is unchanged either way — only how many iframes exist at
once, and where they're allowed to load from, differs.

Trade-off to flag for whoever implements this: the worker/parallel variant
uses more memory (one full engine instance per in-flight diagram) and has
a slightly longer per-diagram startup (iframe creation + engine load each
time) than the sequential variant. For a typical README or issue with a
handful of diagrams this is a non-issue; it's worth measuring for pages
with dozens.

## Potential Enhancements

- **Lazy loading.** Only create iframes for diagrams visible in the viewport
  (IntersectionObserver). This keeps page load fast even for READMEs with
  many diagrams.
- **Caching.** Hash the PlantUML source and cache the SVG output in
  `sessionStorage` or a service worker to skip re-rendering on navigation.
- **Size budget.** `plantuml.js` is several MB. A lazy-load strategy
  (only fetch when a ` ```plantuml ` block is detected) avoids impacting
  pages without diagrams.

## Files in This Directory

This file is shipped next to the engine and the pages it describes (the
`js-plantuml` zip, the npm packages, the project site). In the PlantUML
repository, it lives in `targets/plantuml-js/web/`, and `gradlew :plantuml-js:jsBuild`
assembles these files flat next to `plantuml.js`.

| File | Description |
|------|-------------|
| `plantuml.js` | TeaVM-compiled PlantUML engine (generated by the build). |
| `viz-global.js` | Graphviz (Viz.js) layout engine. |
| `index-basic.html` | Minimal demo (textarea + live render). |
| `index-basic-dark.html` | Same, with dark mode. |
| `index.html` | Full playground with split editor. |
| `index-collection.html` | Multi-diagram collection page. |
| `main.js` | Playground logic (renderer, resize, controls). |
| `main.css` | Playground styles. |
| `github-integration-poc.html` | GitHub integration PoC (basic) — renders diagrams sequentially in the main thread using a serialized queue. Simpler, lower memory usage, but blocks on a render queue. Live: [github-integration-poc.html](https://plantuml.github.io/plantuml/js-plantuml/github-integration-poc.html) |
| `github-integration-web-worker-poc.html` | GitHub integration PoC (worker variant) — renders each diagram in its own hidden iframe, enabling parallel rendering without blocking the main thread. Higher memory usage (one engine instance per iframe) but better responsiveness. Live: [github-integration-web-worker-poc.html](https://plantuml.github.io/plantuml/js-plantuml/github-integration-web-worker-poc.html) |
| `GITHUB_INTEGRATION.md` | **This file** — documentation. |

The PlantUML repository also has the same proposal adapted for other hosts, in
`docs/`: `NOTION_INTEGRATION.md` (and `NOTION_EMBED_HOWTO.md`, a zero-code
workaround usable today), `OUTLINE_INTEGRATION.md`, `OBSIDIAN_INTEGRATION.md`
(the `obsidian-plantuml` community plugin) and `LOGSEQ_INTEGRATION.md` (the
`logseq-plantuml-plugin` community plugin).
