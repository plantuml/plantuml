package net.sourceforge.plantuml.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The URL allowlist ({@code plantuml.allowlist.url}) matches a URL on its
 * scheme, host, port and path, not on a text prefix. The rule is checked on the
 * JVM ({@link SURL#isUrlOk()}) and on the C build ({@link UrlPolicy}).
 */
class UrlAllowListTest {

	private String oldAllowList;
	private SecurityProfile oldProfile;

	@BeforeEach
	void setUp() {
		oldAllowList = System.getProperty(SecurityUtils.ALLOWLIST_URL);
		oldProfile = SecurityUtils.replaceSecurityProfile(SecurityProfile.ALLOWLIST);
	}

	@AfterEach
	void tearDown() {
		SecurityUtils.replaceSecurityProfile(oldProfile);
		if (oldAllowList == null)
			System.clearProperty(SecurityUtils.ALLOWLIST_URL);
		else
			System.setProperty(SecurityUtils.ALLOWLIST_URL, oldAllowList);
	}

	@ParameterizedTest(name = "{0} | {1} -> {2}")
	@CsvSource(delimiter = '|', value = {
			// the host must be the same, not only start with the same text
			"https://trusted.example | https://trusted.example/private | true",
			"https://trusted.example | https://trusted.example | true",
			"https://trusted.example | https://TRUSTED.example/private | true",
			"https://trusted.example | https://trusted.example.attacker.invalid/private | false",
			"https://trusted.example | https://trusted.example.attacker.invalid:9443/private | false",
			"https://trusted.example | https://trusted.examplex/ | false",
			// the port must be the same, the default one of the scheme when none is written
			"https://trusted.example | https://trusted.example:9443/private | false",
			"https://trusted.example | https://trusted.example:443/private | true",
			"https://trusted.example | https://trusted.example:80/private | false",
			"https://trusted.example:443/ | https://trusted.example/private | true",
			"http://trusted.example | http://trusted.example:80/private | true",
			"http://trusted.example:8080 | http://trusted.example:8080/private | true",
			"http://trusted.example:8080 | http://trusted.example/private | false",
			"http://trusted.example:8080 | http://trusted.example:80800/private | false",
			// the scheme must be the same
			"https://trusted.example | http://trusted.example/private | false",
			// the path must start with the one of the entry, on a segment boundary
			"https://trusted.example/repo | https://trusted.example/repo/a.puml | true",
			"https://trusted.example/repo | https://trusted.example/repo?x=1 | true",
			"https://trusted.example/repo | https://trusted.example/repository | false",
			"https://trusted.example/repo/ | https://trusted.example/repo/a.puml | true",
			"https://trusted.example/repo/ | https://trusted.example/other | false",
			"https://trusted.example/repo/ | https://trusted.example/repo/../admin | false",
			"https://trusted.example/repo/ | https://trusted.example/repo/%2e%2e/admin | false",
			// user information
			"https://trusted.example | https://user@trusted.example/private | true",
			"https://trusted.example | https://trusted.example@attacker.invalid/private | false",
			// entries that are empty or not absolute URLs cover nothing
			"https://other.example;;https://another.example | https://attacker.invalid/ | false",
			"https:// | https://attacker.invalid/ | false",
			"trusted.example | https://trusted.example/ | false",
			"https://other.example;https://trusted.example | https://trusted.example/private | true", })
	void allowListMatchesSchemeHostPortAndPath(String allowList, String url, boolean expected) {
		System.setProperty(SecurityUtils.ALLOWLIST_URL, allowList);

		final SURL surl = SURL.create(url);
		final boolean jvm = surl != null && surl.isUrlOk();
		assertEquals(expected, jvm, "SURL.isUrlOk()");
		assertEquals(expected, UrlPolicy.isAllowed(url), "UrlPolicy.isAllowed()");
	}

}
