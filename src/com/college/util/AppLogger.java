package com.college.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Centralized application logger writing internal diagnostics to logs/app.log
 * without exposing raw stack traces or secrets to end users.
 */
public final class AppLogger {
	private static final Logger LOGGER = Logger.getLogger("com.college");
	private static boolean initialized = false;

	private AppLogger() {
	}

	public static synchronized void init() {
		if (initialized) {
			return;
		}
		LOGGER.setUseParentHandlers(false);
		LOGGER.setLevel(Level.INFO);
		try {
			Path logDir = Paths.get("logs");
			if (!Files.exists(logDir)) {
				Files.createDirectories(logDir);
			}
			FileHandler handler = new FileHandler("logs/app.log", true);
			handler.setFormatter(new SimpleFormatter());
			LOGGER.addHandler(handler);
		} catch (IOException e) {
			// Fallback silently if log directory is not writable; never crash app startup.
		}
		initialized = true;
	}

	public static void info(String message) {
		init();
		LOGGER.info(message);
	}

	public static void warn(String message) {
		init();
		LOGGER.warning(message);
	}

	public static void error(String message, Throwable throwable) {
		init();
		LOGGER.log(Level.SEVERE, message, throwable);
	}
}
