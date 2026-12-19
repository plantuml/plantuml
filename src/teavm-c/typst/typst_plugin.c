/*
 * PlantUML as a Typst plugin (https://typst.app/docs/reference/foundations/plugin/).
 *
 * The plugin runs the command line of the C build (net.sourceforge.plantuml.Run)
 * as "plantuml -pipe <options>": the diagram is its standard input, the image
 * its standard output.
 *
 * Typst gives no system interface to a plugin: its only imports are the two
 * functions of the protocol below. The streams of native/plantuml_stdin.h
 * (StdinStream and StdoutStream: the diagram and the image) are therefore
 * memory buffers, and the WASI functions that wasi-libc imports are defined here
 * (what wasi-stub would do, but useful): what the C library writes on the
 * standard output or error (System.out, System.err: !log, diagnostics) is kept
 * apart from the image, as a message; there is no file system, no environment,
 * and the clock is stopped (a Typst plugin must be deterministic).
 *
 * Exported function, from Typst: render(source, options) where both are bytes,
 * options being the command line options separated by line feeds (for
 * instance "-tsvg"). The result is the standard output, as with -pipe: when the
 * diagram has an error, PlantUML still writes the image of the error. The plugin
 * fails (with the standard error as message) only when there is no output.
 */
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asyncify_setjmp.h"

#define TYPST(name) __attribute__((import_module("typst_env"), import_name(name)))
TYPST("wasm_minimal_protocol_send_result_to_host") void send_result_to_host(const uint8_t *ptr, size_t len);
TYPST("wasm_minimal_protocol_write_args_to_buffer") void write_args_to_buffer(uint8_t *ptr);

int teavm_main(int argc, char **argv);

/* Top of the shadow stack of TeaVM (the frames that its GC scans), see stack.h */
struct TeaVM_StackFrame;
extern struct TeaVM_StackFrame *teavm_stackTop;
void __wasm_call_ctors(void);

typedef struct {
	uint8_t *data;
	size_t len;
	size_t cap;
} buffer;

static void append(buffer *b, const uint8_t *p, size_t n) {
	if (b->len + n > b->cap) {
		b->cap = (b->len + n) * 2 + 1024;
		b->data = realloc(b->data, b->cap);
	}
	memcpy(b->data + b->len, p, n);
	b->len += n;
}

/* out: the image (StdoutStream); err: every message */
static buffer out, err;
static const uint8_t *in;
static size_t in_len, in_pos;

/* ---- native/plantuml_stdin.h ---- */

int32_t plantuml_stdin_read(int8_t *dest, int32_t length) {
	if (length <= 0)
		return 0;
	if (in_pos >= in_len)
		return -1;
	size_t n = (size_t) length;
	if (n > in_len - in_pos)
		n = in_len - in_pos;
	memcpy(dest, in + in_pos, n);
	in_pos += n;
	return (int32_t) n;
}

int32_t plantuml_stdout_write(const int8_t *src, int32_t length) {
	if (length > 0)
		append(&out, (const uint8_t *) src, (size_t) length);
	return 0;
}

int32_t plantuml_stderr_write(const int8_t *src, int32_t length) {
	if (length > 0)
		append(&err, (const uint8_t *) src, (size_t) length);
	return 0;
}

/* ---- WASI preview 1, as seen by wasi-libc ---- */

#define WASI(name) __imported_wasi_snapshot_preview1_##name
#define ERRNO_BADF 8
#define ERRNO_NOSYS 52
#define ERRNO_SPIPE 70
#define ERRNO_NOENT 44

typedef struct {
	uint8_t *buf;
	uint32_t len;
} iovec;

#define PTR(type, address) ((type *) (intptr_t) (address))

int32_t WASI(fd_write)(int32_t fd, int32_t iovs, int32_t count, int32_t written) {
	const iovec *v = PTR(const iovec, iovs);
	uint32_t total = 0;
	if (fd != 1 && fd != 2)
		return ERRNO_BADF;
	for (int32_t i = 0; i < count; i++) {
		append(&err, v[i].buf, v[i].len);
		total += v[i].len;
	}
	*PTR(uint32_t, written) = total;
	return 0;
}

int32_t WASI(fd_read)(int32_t fd, int32_t iovs, int32_t count, int32_t nread) {
	const iovec *v = PTR(const iovec, iovs);
	if (fd != 0)
		return ERRNO_BADF;
	*PTR(uint32_t, nread) = 0; /* the diagram is read by plantuml_stdin_read */
	return 0;
}

int32_t WASI(fd_fdstat_get)(int32_t fd, int32_t stat) {
	if (fd < 0 || fd > 2)
		return ERRNO_BADF;
	memset(PTR(void, stat), 0, 24);
	*PTR(uint8_t, stat) = 2; /* character device */
	return 0;
}

int32_t WASI(args_sizes_get)(int32_t count, int32_t size) {
	*PTR(uint32_t, count) = 0;
	*PTR(uint32_t, size) = 0;
	return 0;
}

int32_t WASI(args_get)(int32_t argv, int32_t buf) {
	return 0;
}

int32_t WASI(environ_sizes_get)(int32_t count, int32_t size) {
	*PTR(uint32_t, count) = 0;
	*PTR(uint32_t, size) = 0;
	return 0;
}

int32_t WASI(environ_get)(int32_t environ, int32_t buf) {
	return 0;
}

int32_t WASI(clock_time_get)(int32_t id, int64_t precision, int32_t time) {
	*PTR(uint64_t, time) = 0;
	return 0;
}

int32_t WASI(clock_res_get)(int32_t id, int32_t resolution) {
	*PTR(uint64_t, resolution) = 1;
	return 0;
}

int32_t WASI(random_get)(int32_t buf, int32_t len) {
	/* Deterministic, as everything in a Typst plugin */
	memset(PTR(void, buf), 0x42, (size_t) len);
	return 0;
}

int32_t WASI(fd_close)(int32_t fd) {
	return ERRNO_BADF;
}

int32_t WASI(fd_seek)(int32_t fd, int64_t offset, int32_t whence, int32_t position) {
	return ERRNO_SPIPE;
}

int32_t WASI(fd_prestat_get)(int32_t fd, int32_t prestat) {
	return ERRNO_BADF; /* no preopened directory: no file system */
}

int32_t WASI(fd_prestat_dir_name)(int32_t fd, int32_t path, int32_t len) {
	return ERRNO_BADF;
}

void WASI(proc_exit)(int32_t code) {
	asj_exit(code);
}

/* The other functions that the C library may import: no file system */
int32_t WASI(fd_filestat_get)(int32_t fd, int32_t stat) { return ERRNO_BADF; }
int32_t WASI(fd_readdir)(int32_t fd, int32_t buf, int32_t len, int64_t cookie, int32_t used) { return ERRNO_BADF; }
int32_t WASI(fd_sync)(int32_t fd) { return ERRNO_BADF; }
int32_t WASI(fd_tell)(int32_t fd, int32_t position) { return ERRNO_BADF; }
int32_t WASI(fd_fdstat_set_flags)(int32_t fd, int32_t flags) { return ERRNO_BADF; }
int32_t WASI(fd_filestat_set_times)(int32_t fd, int64_t atim, int64_t mtim, int32_t flags) { return ERRNO_BADF; }
int32_t WASI(path_open)(int32_t fd, int32_t dirflags, int32_t path, int32_t path_len, int32_t oflags,
		int64_t rights, int64_t inheriting, int32_t fdflags, int32_t opened) { return ERRNO_NOENT; }
int32_t WASI(path_filestat_get)(int32_t fd, int32_t flags, int32_t path, int32_t path_len, int32_t stat) { return ERRNO_NOENT; }
int32_t WASI(path_filestat_set_times)(int32_t fd, int32_t flags, int32_t path, int32_t path_len,
		int64_t atim, int64_t mtim, int32_t fst_flags) { return ERRNO_NOENT; }
int32_t WASI(path_create_directory)(int32_t fd, int32_t path, int32_t path_len) { return ERRNO_NOSYS; }
int32_t WASI(path_remove_directory)(int32_t fd, int32_t path, int32_t path_len) { return ERRNO_NOSYS; }
int32_t WASI(path_unlink_file)(int32_t fd, int32_t path, int32_t path_len) { return ERRNO_NOSYS; }
int32_t WASI(path_rename)(int32_t fd, int32_t old_path, int32_t old_len, int32_t new_fd, int32_t new_path, int32_t new_len) { return ERRNO_NOSYS; }
int32_t WASI(path_readlink)(int32_t fd, int32_t path, int32_t path_len, int32_t buf, int32_t buf_len, int32_t used) { return ERRNO_NOENT; }
int32_t WASI(poll_oneoff)(int32_t in, int32_t out, int32_t count, int32_t events) { return ERRNO_NOSYS; }
int32_t WASI(sched_yield)(void) { return 0; }

/* ---- The function called by Typst ---- */

__attribute__((export_name("render")))
int32_t render(size_t source_len, size_t options_len) {
	static int initialized = 0;
	if (initialized == 0) {
		__wasm_call_ctors();
		initialized = 1;
	}

	uint8_t *args = malloc(source_len + options_len + 1);
	write_args_to_buffer(args);
	args[source_len + options_len] = 0;

	/* argv: plantuml -pipe <one option per line> */
	int argc = 2;
	for (size_t i = 0; i < options_len; i++)
		if (args[source_len + i] == '\n')
			argc++;
	char **argv = calloc(argc + 2, sizeof(char *));
	argc = 0;
	argv[argc++] = "plantuml";
	argv[argc++] = "-pipe";
	if (options_len > 0) {
		char *option = (char *) args + source_len;
		for (;;) {
			char *lf = strchr(option, '\n');
			if (lf != NULL)
				*lf = 0;
			if (*option != 0)
				argv[argc++] = option;
			if (lf == NULL)
				break;
			option = lf + 1;
		}
	}
	argv[argc] = NULL;

	in = args;
	in_len = source_len;
	in_pos = 0;
	out.len = 0;
	err.len = 0;

	/* exit() (cli/Exit.java) drops the call stack without releasing the frames
	 * of the shadow stack: the next call must not see them */
	struct TeaVM_StackFrame *const stack_top = teavm_stackTop;
	const int code = asj_run(teavm_main, argc, argv);
	teavm_stackTop = stack_top;

	int32_t status = 0;
	if (out.len > 0) {
		send_result_to_host(out.data, out.len);
	} else {
		static const char prefix[] = "PlantUML failed (exit code ";
		char head[64];
		buffer message = { 0 };
		append(&message, (const uint8_t *) prefix, sizeof prefix - 1);
		const int n = snprintf(head, sizeof head, "%d)\n", code);
		append(&message, (const uint8_t *) head, (size_t) n);
		append(&message, err.data == NULL ? (const uint8_t *) "" : err.data, err.len);
		send_result_to_host(message.data, message.len);
		free(message.data);
		status = 1;
	}
	free(argv);
	free(args);
	return status;
}
