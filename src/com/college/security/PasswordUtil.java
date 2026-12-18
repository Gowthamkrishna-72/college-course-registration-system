package com.college.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility for secure password hashing (PBKDF2WithHmacSHA256), constant-time
 * verification, and password strength validation.
 */
public final class PasswordUtil {
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final String PREFIX = "pbkdf2_sha256";
	private static final int ITERATIONS = 120_000;
	private static final int SALT_BYTES = 16;
	private static final int KEY_BITS = 256;
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordUtil() {
	}

	/**
	 * Hashes a plaintext password using PBKDF2WithHmacSHA256 with a unique random salt.
	 */
	public static String hashPassword(String plainPassword) {
		if (plainPassword == null || plainPassword.isBlank()) {
			throw new IllegalArgumentException("Password must not be blank");
		}
		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);
		byte[] hash = pbkdf2(plainPassword.toCharArray(), salt, ITERATIONS, KEY_BITS);
		return PREFIX + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$"
				+ Base64.getEncoder().encodeToString(hash);
	}

	/**
	 * Verifies a plaintext password against a stored PBKDF2 hash (or legacy plaintext
	 * value for backward compatibility during migration) using constant-time comparison.
	 */
	public static boolean verifyPassword(String plainPassword, String storedPassword) {
		if (plainPassword == null || storedPassword == null) {
			return false;
		}
		if (!isHashed(storedPassword)) {
			return MessageDigest.isEqual(plainPassword.getBytes(StandardCharsets.UTF_8),
					storedPassword.getBytes(StandardCharsets.UTF_8));
		}
		String[] parts = storedPassword.split("\\$");
		if (parts.length != 4) {
			return false;
		}
		try {
			int iterations = Integer.parseInt(parts[1]);
			byte[] salt = Base64.getDecoder().decode(parts[2]);
			byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
			byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt, iterations, expectedHash.length * 8);
			return MessageDigest.isEqual(expectedHash, actualHash);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * Returns true if the stored string is already hashed in PBKDF2 format.
	 */
	public static boolean isHashed(String storedPassword) {
		return storedPassword != null && storedPassword.startsWith(PREFIX + "$");
	}

	/**
	 * Validates password complexity. Returns null if valid, or an error message if invalid.
	 */
	public static String validatePasswordStrength(String password) {
		if (password == null || password.isBlank()) {
			return "Password is required.";
		}
		if (password.length() < 8) {
			return "Password must be at least 8 characters long.";
		}
		boolean hasLetter = false;
		boolean hasDigit = false;
		for (char c : password.toCharArray()) {
			if (Character.isLetter(c)) {
				hasLetter = true;
			} else if (Character.isDigit(c)) {
				hasDigit = true;
			}
		}
		if (!hasLetter || !hasDigit) {
			return "Password must contain at least one letter and one number.";
		}
		return null;
	}

	private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
		PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			return factory.generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("Password hashing algorithm unavailable", e);
		} finally {
			spec.clearPassword();
		}
	}
}
