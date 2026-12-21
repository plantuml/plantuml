/*
 * Signs src/main/resources/net/sourceforge/plantuml/error/messages.yaml with the
 * private key that goes with the public key of Dedication.java (E and N).
 *
 * Usage, from the repository root (JDK 11+, no build needed):
 *
 *   java tools/generators/messages-signature/SignMessages.java <private-key.txt> [messages.yaml]
 *   java tools/generators/messages-signature/SignMessages.java --check [messages.yaml]
 *
 * The signature is the standard SHA512withRSA of Java (PKCS#1 v1.5, SHA-512) of
 * everything before the signature line, line breaks written \n. PlantUML checks
 * it with BigInteger only (MessagesSignature), and so does --check here, with
 * the standard Java API: both have to agree.
 */

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignMessages {

	private static final Path DEDICATION = Paths
			.get("src/main/java/net/sourceforge/plantuml/dedication/Dedication.java");
	private static final Path MESSAGES = Paths.get("src/main/resources/net/sourceforge/plantuml/error/messages.yaml");

	private static final String PREFIX = "# signature: ";

	public static void main(String[] args) throws Exception {
		if (args.length < 1 || args.length > 2) {
			System.err.println("Usage: java tools/generators/messages-signature/SignMessages.java <private-key.txt> [messages.yaml]");
			System.err.println("       java tools/generators/messages-signature/SignMessages.java --check [messages.yaml]");
			System.exit(2);
		}
		final Path messages = args.length == 2 ? Paths.get(args[1]) : MESSAGES;
		final String dedication = new String(Files.readAllBytes(DEDICATION), StandardCharsets.UTF_8);
		final BigInteger e = readBigInteger(dedication, "E");
		final BigInteger n = readBigInteger(dedication, "N");

		if (args[0].equals("--check")) {
			final boolean ok = check(messages, e, n);
			System.out.println(messages + (ok ? ": valid signature" : ": MISSING OR INVALID signature"));
			System.exit(ok ? 0 : 1);
		}

		final BigInteger d;
		try {
			d = readPrivateExponent(Paths.get(args[0]));
		} catch (IllegalArgumentException ex) {
			System.err.println(ex.getMessage());
			System.exit(1);
			return;
		}
		if (isKeyPair(e, d, n) == false) {
			System.err.println("This private key does not go with the public key of " + DEDICATION);
			System.exit(1);
		}

		final String content = unsignedContent(new String(Files.readAllBytes(messages), StandardCharsets.UTF_8));
		final Signature signer = Signature.getInstance("SHA512withRSA");
		signer.initSign(privateKey(n, d));
		signer.update(content.getBytes(StandardCharsets.UTF_8));
		final String signature = Base64.getEncoder().encodeToString(signer.sign());

		Files.write(messages, (content + PREFIX + signature + "\n").getBytes(StandardCharsets.UTF_8));
		if (check(messages, e, n) == false) {
			System.err.println("The signature just written does not check: " + messages);
			System.exit(1);
		}
		System.out.println(messages + ": signed");
	}

	// "static public final BigInteger N = new BigInteger("6419...");" in Dedication.java
	private static BigInteger readBigInteger(String java, String name) {
		final Matcher m = Pattern.compile("\\b" + name + "\\s*=\\s*new\\s+BigInteger\\(\\s*\"(\\d+)\"").matcher(java);
		if (m.find() == false)
			throw new IllegalStateException("No " + name + " in " + DEDICATION);
		return new BigInteger(m.group(1));
	}

	private static BigInteger readPrivateExponent(Path file) throws Exception {
		final String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).replace("﻿", "").trim();
		if (text.matches("\\d+") == false)
			throw new IllegalArgumentException(file + " must hold the private exponent D, in decimal, on one line");
		return new BigInteger(text);
	}

	// Without printing anything about D: (m^E)^D must give m back
	private static boolean isKeyPair(BigInteger e, BigInteger d, BigInteger n) {
		final BigInteger m = new BigInteger("31415926535897932384626433832795028841971");
		return m.modPow(e, n).modPow(d, n).equals(m);
	}

	private static PrivateKey privateKey(BigInteger n, BigInteger d) throws Exception {
		return KeyFactory.getInstance("RSA").generatePrivate(new RSAPrivateKeySpec(n, d));
	}

	private static PublicKey publicKey(BigInteger n, BigInteger e) throws Exception {
		return KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(n, e));
	}

	/**
	 * The text without its signature lines at the end, line breaks written \n, and
	 * ending with exactly one line break: what is signed.
	 */
	static String unsignedContent(String text) {
		final String[] lines = text.replace("\r\n", "\n").split("\n", -1);
		int end = lines.length;
		while (end > 0 && (lines[end - 1].isEmpty() || lines[end - 1].startsWith(PREFIX)))
			end--;

		final StringBuilder sb = new StringBuilder();
		for (int i = 0; i < end; i++)
			sb.append(lines[i]).append('\n');
		return sb.toString();
	}

	private static boolean check(Path messages, BigInteger e, BigInteger n) throws Exception {
		final String text = new String(Files.readAllBytes(messages), StandardCharsets.UTF_8).replace("\r\n", "\n");
		int end = text.length();
		while (end > 0 && text.charAt(end - 1) == '\n')
			end--;
		final int lineStart = text.lastIndexOf('\n', end - 1) + 1;
		final String lastLine = text.substring(lineStart, end);
		if (lastLine.startsWith(PREFIX) == false)
			return false;

		final byte[] signature;
		try {
			signature = Base64.getDecoder().decode(lastLine.substring(PREFIX.length()).trim());
		} catch (IllegalArgumentException ex) {
			return false;
		}
		final Signature verifier = Signature.getInstance("SHA512withRSA");
		verifier.initVerify(publicKey(n, e));
		verifier.update(text.substring(0, lineStart).getBytes(StandardCharsets.UTF_8));
		try {
			return verifier.verify(signature);
		} catch (java.security.SignatureException ex) {
			return false;
		}
	}

}
