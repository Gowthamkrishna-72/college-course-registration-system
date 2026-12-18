package com.college.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.college.security.PasswordUtil;
import com.college.util.AppLogger;

/**
 * Loads application configuration from OS environment variables and an optional
 * local .env file (without overriding existing OS environment variables).
 */
public final class AppConfig {
	private static final Map<String, String> DOT_ENV = loadDotEnv();
	private static final String DEFAULT_DEV_ADMIN_PASSWORD = "admin123";

	private AppConfig() {
	}

	public static String get(String key, String defaultValue) {
		String envVal = System.getenv(key);
		if (envVal != null && !envVal.isBlank()) {
			return envVal.trim();
		}
		String dotEnvVal = DOT_ENV.get(key);
		if (dotEnvVal != null && !dotEnvVal.isBlank()) {
			return dotEnvVal.trim();
		}
		return defaultValue;
	}

	public static String getEnvironment() {
		return get("APP_ENV", "development").toLowerCase();
	}

	public static boolean isProduction() {
		return "production".equals(getEnvironment());
	}

	public static String getDatabasePath() {
		return get("APP_DB_PATH", "database.ser");
	}

	public static String getAdminEmail() {
		return get("APP_ADMIN_EMAIL", "admin@svnit.ac.in");
	}

	/**
	 * Returns a PBKDF2-hashed administrator password derived from APP_ADMIN_PASSWORD.
	 * In production mode, APP_ADMIN_PASSWORD must be explicitly configured.
	 */
	public static String getAdminPasswordHash() {
		String configured = get("APP_ADMIN_PASSWORD", null);
		if (configured == null || configured.isBlank()) {
			if (isProduction()) {
				throw new IllegalStateException(
						"APP_ADMIN_PASSWORD must be set when APP_ENV=production.");
			}
			AppLogger.warn("APP_ADMIN_PASSWORD is not set; using development default admin password.");
			System.out.println("[WARN] APP_ADMIN_PASSWORD not set; using development default. Set it in .env for production.");
			return PasswordUtil.hashPassword(DEFAULT_DEV_ADMIN_PASSWORD);
		}
		return PasswordUtil.hashPassword(configured);
	}

	public static int getMaxLoginAttempts() {
		return parsePositiveInt(get("APP_MAX_LOGIN_ATTEMPTS", "5"), 5);
	}

	public static int getLockoutSeconds() {
		return parsePositiveInt(get("APP_LOCKOUT_SECONDS", "60"), 60);
	}

	private static int parsePositiveInt(String value, int fallback) {
		try {
			int parsed = Integer.parseInt(value);
			return parsed > 0 ? parsed : fallback;
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static Map<String, String> loadDotEnv() {
		Map<String, String> map = new HashMap<>();
		Path envPath = Paths.get(".env");
		if (!Files.exists(envPath) || !Files.isRegularFile(envPath)) {
			return map;
		}
		try {
			List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
			for (String rawLine : lines) {
				String line = rawLine.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				int eqIdx = line.indexOf('=');
				if (eqIdx <= 0) {
					continue;
				}
				String key = line.substring(0, eqIdx).trim();
				String val = line.substring(eqIdx + 1).trim();
				if ((val.startsWith("\"") && val.endsWith("\""))
						|| (val.startsWith("'") && val.endsWith("'"))) {
					val = val.substring(1, val.length() - 1);
				}
				map.put(key, val);
			}
		} catch (IOException e) {
			AppLogger.error("Failed to read .env file", e);
		}
		return map;
	}
}
