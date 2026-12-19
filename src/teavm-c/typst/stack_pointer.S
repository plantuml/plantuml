# Access to the stack pointer of the C code (a global that C cannot name), so
# that longjmp gives back the stack of the frame of setjmp.

	.globaltype __stack_pointer, i32

	.globl asj_get_sp
	.type asj_get_sp,@function
asj_get_sp:
	.functype asj_get_sp () -> (i32)
	global.get __stack_pointer
	end_function

	.globl asj_set_sp
	.type asj_set_sp,@function
asj_set_sp:
	.functype asj_set_sp (i32) -> ()
	local.get 0
	global.set __stack_pointer
	end_function
