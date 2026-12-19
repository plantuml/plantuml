/* setjmp/longjmp for WebAssembly WITHOUT the exceptions proposal, which Typst's
 * Wasm engine (wasmi) does not support. Found before wasi-libc's <setjmp.h>
 * (which needs that proposal) because this folder comes first in the include path.
 * Built on Binaryen's Asyncify, as Ruby's WASI port does: see asyncify_setjmp.c. */
#pragma once

typedef struct asj_env {
	int state;   /* ASJ_FRESH, ASJ_CAPTURING, ASJ_CAPTURED or ASJ_RETURNING */
	int payload; /* value given to longjmp */
	int idx;     /* position of the capture in the registry of live captures */
	void *sp;    /* __stack_pointer at setjmp time */
	char *data;  /* copy of the Asyncify data that rebuilds the call stack */
	int len;
} asj_env;

typedef asj_env jmp_buf[1];

int asj_setjmp_internal(asj_env *env);
void asj_longjmp(asj_env *env, int value);
void asj_release(asj_env *env);

#define setjmp(env) ((env)[0].state = 0, asj_setjmp_internal(env))
#define longjmp(env, value) asj_longjmp(env, value)
