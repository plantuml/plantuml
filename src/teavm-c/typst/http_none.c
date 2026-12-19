/* plantuml_http.h for the Typst plugin: a plugin has no network, so
 * "!include https://..." reports that no HTTP client is available. */
#include "plantuml_http.h"

int32_t plantuml_http_fetch(const int8_t *url, int32_t urlLength, int32_t timeoutMs, int32_t maxBytes,
		int32_t flags) {
	return PLANTUML_HTTP_NOT_AVAILABLE;
}

int32_t plantuml_http_read(int8_t *dest, int32_t length) {
	return 0;
}

void plantuml_http_release(void) {
}
