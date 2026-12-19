#pragma once
/* Runs function(argc, argv) under the control of asyncify_setjmp.c: the
 * function may call setjmp, longjmp and asj_exit. Returns its result, or the
 * code given to asj_exit. */
int asj_run(int (*function)(int, char **), int argc, char **argv);
void asj_exit(int code);
extern long asj_capture_count;
