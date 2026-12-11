package net.sourceforge.plantuml.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SURLAllowlistBoundaryTest {
	@Test
	void allowlistMustNotAuthorizeHostSuffixOrAlternatePort() {
		String oldAllowlist = System.getProperty(SecurityUtils.ALLOWLIST_URL);
		SecurityProfile oldProfile = SecurityUtils.replaceSecurityProfile(SecurityProfile.ALLOWLIST);
		try {
			System.setProperty(SecurityUtils.ALLOWLIST_URL, "https://trusted.example");
			assertFalse(SURL.create("https://trusted.example.attacker.invalid:9443/private").isUrlOk(),
					"an unlisted hostname must be denied");
			assertFalse(SURL.create("https://trusted.example:9443/private").isUrlOk(),
					"an unlisted port must be denied");
			assertTrue(SURL.create("https://trusted.example/private").isUrlOk(),
					"the allowlisted host must remain accessible");
		} finally {
			SecurityUtils.replaceSecurityProfile(oldProfile);
			if (oldAllowlist == null)
				System.clearProperty(SecurityUtils.ALLOWLIST_URL);
			else
				System.setProperty(SecurityUtils.ALLOWLIST_URL, oldAllowlist);
		}
	}
}
