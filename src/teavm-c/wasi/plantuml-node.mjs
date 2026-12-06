// Runs plantuml.wasm (the C build compiled for WASI) with Node.js 22 or later (node:wasi),
// like the native executable. See "WebAssembly (WASI)" in src/teavm-c/README.md.
//
//   node --stack-size=60000 plantuml-node.mjs path/to/plantuml.wasm -tsvg diagram.puml
//
// The whole file system is visible and the module starts in the current folder, as with
// plantuml-wasmtime.sh. node:wasi is not a sandbox: do not run untrusted modules with it.
import { readFile } from 'node:fs/promises';
import { WASI } from 'node:wasi';
import process from 'node:process';

const [module, ...args] = process.argv.slice(2);
if (module === undefined) {
	console.error('usage: node plantuml-node.mjs <plantuml.wasm> [plantuml arguments]');
	process.exit(2);
}
process.removeAllListeners('warning'); // "WASI is an experimental feature"
const wasi = new WASI({
	version: 'preview1',
	args: ['plantuml', ...args],
	env: { PWD: process.cwd() },
	preopens: { '/': '/' },
	returnOnExit: true,
});
const instance = await WebAssembly.instantiate(await WebAssembly.compile(await readFile(module)),
	wasi.getImportObject());
process.exitCode = wasi.start(instance);
