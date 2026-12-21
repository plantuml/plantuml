/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 */
package net.sourceforge.plantuml.error.messages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAKeyGenParameterSpec;
import java.util.ArrayList;
import java.util.Base64;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class MessagesSignatureTest {

	private static final String CONTENT = "rules:\n  - id: r\n    message: m\nmessages:\n  m:\n    text: hi\n";

	// The same shape as the key of Dedication: E = 47, a modulus that is not a whole number of bytes
	private static KeyPair key;
	private static KeyPair otherKey;
	private static BigInteger e;
	private static BigInteger n;

	@BeforeAll
	static void generateKeys() throws Exception {
		final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
		generator.initialize(new RSAKeyGenParameterSpec(2050, BigInteger.valueOf(47)));
		key = generator.generateKeyPair();
		otherKey = generator.generateKeyPair();
		e = ((RSAPublicKey) key.getPublic()).getPublicExponent();
		n = ((RSAPublicKey) key.getPublic()).getModulus();
	}

	// What tools/generators/messages-signature/SignMessages.java does: the standard SHA512withRSA of Java
	private static String signatureOf(String content, KeyPair keyPair) throws Exception {
		final Signature signer = Signature.getInstance("SHA512withRSA");
		signer.initSign(keyPair.getPrivate());
		signer.update(content.getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(signer.sign());
	}

	private static String signed(String content) throws Exception {
		return content + MessagesSignature.PREFIX + signatureOf(content, key) + "\n";
	}

	private static String verify(String text) {
		return MessagesSignature.verify(text.getBytes(StandardCharsets.UTF_8), e, n);
	}

	@Test
	void validSignature() throws Exception {
		assertEquals(CONTENT, verify(signed(CONTENT)));
	}

	@Test
	void blockLengthFollowsTheModulus() {
		// 2050 bits: 257 bytes, as 4102 bits gives 513 for the key of Dedication
		assertEquals(257, MessagesSignature.expectedBlock(CONTENT, n).length);
	}

	@Test
	void windowsLineEndingsAndTrailingLines() throws Exception {
		final String text = signed(CONTENT);
		assertEquals(CONTENT, verify(text.replace("\n", "\r\n")));
		assertEquals(CONTENT, verify(text + "\n\n"));
		assertEquals(CONTENT, verify(text.substring(0, text.length() - 1)));
	}

	@Test
	void missingSignature() {
		assertNull(verify(CONTENT));
		assertNull(verify(""));
	}

	@Test
	void modifiedContent() throws Exception {
		final String text = signed(CONTENT);
		assertNull(verify(text.replace("text: hi", "text: ho")));
		assertNull(verify(text.replace("text: hi", "text: hi ")));
		assertNull(verify("# added\n" + text));
	}

	@Test
	void signatureMustBeTheLastLine() throws Exception {
		assertNull(verify(signed(CONTENT) + "extra: line\n"));
	}

	@Test
	void otherKey() throws Exception {
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + signatureOf(CONTENT, otherKey) + "\n"));
	}

	@Test
	void malformedSignatures() throws Exception {
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + "not*base64!\n"));
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + "\n"));
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + "AAAA\n"));
		// As long as the modulus, but not smaller than it
		final byte[] tooBig = new byte[257];
		java.util.Arrays.fill(tooBig, (byte) 0xFF);
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + Base64.getEncoder().encodeToString(tooBig) + "\n"));
		// The right signature with one bit changed
		final byte[] sig = Base64.getDecoder().decode(signatureOf(CONTENT, key));
		sig[100] ^= 1;
		assertNull(verify(CONTENT + MessagesSignature.PREFIX + Base64.getEncoder().encodeToString(sig) + "\n"));
	}

	@Test
	void loaderNeedsTheSignature() throws Exception {
		final MessagesConfig ok = MessagesLoader.fromBytes(signed(CONTENT).getBytes(StandardCharsets.UTF_8), e, n);
		assertEquals(new ArrayList<String>(), ok.getProblems());
		assertNotNull(ok.getRule("r"));

		final MessagesConfig unsigned = MessagesLoader.fromBytes(CONTENT.getBytes(StandardCharsets.UTF_8), e, n);
		assertTrue(unsigned.getRules().isEmpty());
		assertEquals(1, unsigned.getProblems().size());
		assertTrue(unsigned.getProblems().get(0).contains("signature"));

		final byte[] crlf = signed(CONTENT).replace("\n", "\r\n").getBytes(StandardCharsets.UTF_8);
		assertEquals("hi", MessagesLoader.fromBytes(crlf, e, n).getRule("r").getMessage().getText());

		final byte[] modified = signed(CONTENT).replace("text: hi", "text: ho").getBytes(StandardCharsets.UTF_8);
		assertTrue(MessagesLoader.fromBytes(modified, e, n).getRules().isEmpty());
	}

	@Test
	void realFileIsSignedWithTheDedicationKey() {
		// Fails as long as messages.yaml is not signed with tools/generators/messages-signature/SignMessages.java
		assertEquals(new ArrayList<String>(), MessagesLoader.loadDefault().getProblems());
	}

}
