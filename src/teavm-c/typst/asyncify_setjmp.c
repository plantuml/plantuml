/*
 * setjmp/longjmp (and exit) without the WebAssembly exceptions proposal.
 *
 * TeaVM's C runtime throws the Java exceptions with longjmp. Compiled by
 * wasi-sdk, setjmp/longjmp need the exceptions proposal, which Typst's engine
 * refuses ("exceptions proposal not enabled"). Instead, the module is
 * instrumented by Binaryen's Asyncify (wasm-opt --asyncify), which lets the
 * code unwind the whole call stack into a buffer and rebuild it later:
 *
 * - setjmp unwinds the stack (Asyncify saves every frame), keeps a copy of
 *   the data, then rebuilds the stack at once and returns 0: the copy is a
 *   "photo" of the call stack at setjmp time;
 * - longjmp unwinds the stack (and drops the data), then rebuilds the stack
 *   from the photo of setjmp, which then returns the value of longjmp;
 * - exit unwinds the stack and does not rebuild it: asj_run returns.
 *
 * Unwinding stops in asj_run, which is not instrumented (removelist of
 * wasm-opt): it is the loop that rebuilds the stack, so it must be the
 * outermost function of every call that can reach setjmp, longjmp or exit.
 * asj_setjmp_internal and asj_longjmp must NOT be in the removelist: Asyncify
 * would then think that they never unwind, and their callers would go on
 * running in the middle of an unwind.
 *
 * Same idea as the WASI port of Ruby (wasm/setjmp.c in ruby/ruby).
 * A setjmp costs a copy of the whole call stack: TEAVM_RESTORE_JUMP_BUFFER
 * (patch_runtime.py) releases it at the end of the try block.
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "setjmp.h"
#include "asyncify_setjmp.h"

#define ASYNCIFY(name) __attribute__((import_module("asyncify"), import_name(name)))
ASYNCIFY("start_unwind") void asyncify_start_unwind(void *data);
ASYNCIFY("stop_unwind") void asyncify_stop_unwind(void);
ASYNCIFY("start_rewind") void asyncify_start_rewind(void *data);
ASYNCIFY("stop_rewind") void asyncify_stop_rewind(void);

void *asj_get_sp(void);
void asj_set_sp(void *sp);

enum { ASJ_FRESH = 0, ASJ_CAPTURING = 1, ASJ_CAPTURED = 2, ASJ_RETURNING = 3 };

/* Layout expected by Asyncify: the data grows from cur, and is read back from
 * the end when the stack is rebuilt (it is a stack). */
typedef struct {
	char *cur;
	char *end;
} asj_data;

/* Room for the deepest call stack (all the locals of all the frames) */
#define SCRATCH_SIZE (16 << 20)
static struct {
	asj_data header;
	char buffer[SCRATCH_SIZE];
} scratch;

static asj_data rewind_header;
static asj_env *active;
static int unwinding;
static int exiting;
static int exit_code;
long asj_capture_count;

/* The captures of the setjmp still in use, from the outermost: a capture is
 * freed when its try block ends, or when a longjmp goes past it. */
#define REGISTRY_SIZE (1 << 16)
static char *registry[REGISTRY_SIZE];
static int registry_top;

static void free_above(int idx) {
	while (registry_top > idx)
		free(registry[--registry_top]);
}

static void start_unwind(void) {
	unwinding = 1;
	scratch.header.cur = scratch.buffer;
	scratch.header.end = scratch.buffer + SCRATCH_SIZE;
	asyncify_start_unwind(&scratch.header);
}

int asj_setjmp_internal(asj_env *env) {
	switch (env->state) {
	case ASJ_FRESH:
		env->state = ASJ_CAPTURING;
		env->sp = asj_get_sp();
		active = env;
		start_unwind();
		return -1; /* not seen: the caller unwinds */
	case ASJ_CAPTURING:
		asyncify_stop_rewind();
		env->state = ASJ_CAPTURED;
		return 0;
	case ASJ_RETURNING:
		asyncify_stop_rewind();
		env->state = ASJ_CAPTURED;
		return env->payload;
	}
	abort();
}

void asj_longjmp(asj_env *env, int value) {
	if (env->state != ASJ_CAPTURED) {
		fprintf(stderr, "asyncify_setjmp: longjmp to a jmp_buf in state %d\n", env->state);
		abort();
	}
	free_above(env->idx + 1);
	env->state = ASJ_RETURNING;
	env->payload = value == 0 ? 1 : value;
	active = env;
	start_unwind();
}

void asj_release(asj_env *env) {
	free_above(env->idx);
}

void asj_exit(int code) {
	exiting = 1;
	exit_code = code;
	start_unwind();
}

/* The stack is fully unwound: returns what to rebuild it from */
static void *prepare_rewind(void) {
	asj_env *env = active;
	if (env->state == ASJ_CAPTURING) {
		const int len = (int) (scratch.header.cur - scratch.buffer);
		if (registry_top == REGISTRY_SIZE) {
			fprintf(stderr, "asyncify_setjmp: too many nested setjmp\n");
			abort();
		}
		env->data = malloc(len);
		memcpy(env->data, scratch.buffer, len);
		env->len = len;
		env->idx = registry_top;
		registry[registry_top++] = env->data;
		asj_capture_count++;
	} else {
		asj_set_sp(env->sp);
	}
	rewind_header.cur = env->data + env->len;
	rewind_header.end = env->data + env->len;
	return &rewind_header;
}

int asj_run(int (*function)(int, char **), int argc, char **argv) {
	void *const sp = asj_get_sp();
	exiting = 0;
	for (;;) {
		const int result = function(argc, argv);
		if (unwinding == 0)
			return result;
		asyncify_stop_unwind();
		unwinding = 0;
		if (exiting) {
			/* The whole stack of the program is dropped, with its captures */
			free_above(0);
			asj_set_sp(sp);
			return exit_code;
		}
		asyncify_start_rewind(prepare_rewind());
	}
}
