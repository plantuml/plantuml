/*
 * WASI only: start in the folder given by the environment variable PWD.
 *
 * WASI has no current directory: wasi-libc starts in "/", and resolves a relative
 * path against it. A runtime that mounts the whole file system (wasmtime run
 * --dir /::/ --env PWD="$PWD" plantuml.wasm a.puml) can pass the folder of the
 * caller in PWD, so that "a.puml" and the relative !include work as on the other
 * builds. Without PWD (or if chdir fails), nothing changes.
 */
#ifdef __wasi__

#include <stdlib.h>
#include <unistd.h>

__attribute__((constructor)) static void plantuml_wasi_chdir(void) {
	const char* pwd = getenv("PWD");
	if (pwd != NULL && pwd[0] == '/')
		chdir(pwd);
}

#endif
