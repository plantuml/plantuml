# plantuml_embed_resources(<output> <name>=<file> ...)
#
# Embeds the bytes of every <file> in the executable and registers them, under
# the logical <name> that Java asks for (for instance
# "themes/puml-theme-amiga.puml"), in the table that plantuml_resources.c
# searches: <output> is the C file that defines
#   const plantuml_resource plantuml_resources[];
#   const int32_t plantuml_resources_count;
# It is generated at build time by native/embed_tool.c, and again whenever a
# <file> changes.
# Portable replacement for xxd -i or C23 #embed (MSVC supports neither).
function(plantuml_embed_resources output)
	if (CMAKE_CROSSCOMPILING)
		# The tool runs during the build, on the build machine: when cross-compiling
		# (WebAssembly...), it is built with the compiler of the build machine instead,
		# or given by -DPLANTUML_EMBED_TOOL=<path of an executable built from embed_tool.c>
		if (NOT PLANTUML_EMBED_TOOL)
			find_program(PLANTUML_HOST_CC NAMES cc gcc clang)
			if (NOT PLANTUML_HOST_CC)
				message(FATAL_ERROR "Cross-compiling: no C compiler for the build machine "
					"(cc, gcc, clang) to build embed_tool.c; give -DPLANTUML_EMBED_TOOL=<path>")
			endif()
			set(PLANTUML_EMBED_TOOL ${CMAKE_BINARY_DIR}/host/plantuml_embed_tool)
			file(MAKE_DIRECTORY ${CMAKE_BINARY_DIR}/host)
			execute_process(COMMAND ${PLANTUML_HOST_CC} -O2 -o ${PLANTUML_EMBED_TOOL}
					${PROJECT_SOURCE_DIR}/native/embed_tool.c
				RESULT_VARIABLE host_result)
			if (NOT host_result EQUAL 0)
				message(FATAL_ERROR "Cannot build embed_tool.c with ${PLANTUML_HOST_CC}")
			endif()
		endif()
		set(tool ${PLANTUML_EMBED_TOOL})
	else()
		if (NOT TARGET plantuml_embed_tool)
			add_executable(plantuml_embed_tool ${PROJECT_SOURCE_DIR}/native/embed_tool.c)
		endif()
		set(tool plantuml_embed_tool)
	endif()
	set(list_file ${output}.list)
	set(content "")
	set(files "")
	foreach(pair IN LISTS ARGN)
		string(APPEND content "${pair}\n")
		string(FIND "${pair}" "=" equals)
		math(EXPR path_start "${equals} + 1")
		string(SUBSTRING "${pair}" ${path_start} -1 path)
		list(APPEND files ${path})
	endforeach()
	# (A list file, not arguments: a command line has a length limit)
	file(WRITE ${list_file} "${content}")
	add_custom_command(OUTPUT ${output}
		COMMAND ${tool} ${output} ${list_file}
		DEPENDS ${tool} ${list_file} ${files}
		COMMENT "Embedding resources")
endfunction()
