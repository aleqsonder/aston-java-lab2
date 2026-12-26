package aston.java.lab2.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public final class LoggingConfig {
	private static final Logger LOG = Logger.getLogger(LoggingConfig.class.getName());
	private static final String CONFIG_RESOURCE = "/logging.properties";

	private LoggingConfig() {
	}

	public static void configure() {
		if (System.getProperty("java.util.logging.config.file") != null
			|| System.getProperty("java.util.logging.config.class") != null) {
			return;
		}

		try (InputStream config = LoggingConfig.class.getResourceAsStream(CONFIG_RESOURCE)) {
			if (config == null) {
				System.err.println("Не удалось найти " + CONFIG_RESOURCE + "; используется конфигурация java.util.logging по умолчанию.");
				return;
			}
			LogManager.getLogManager().readConfiguration(config);
			LOG.fine("Конфигурация java.util.logging загружена из " + CONFIG_RESOURCE);
		} catch (IOException e) {
			System.err.println("Не удалось загрузить " + CONFIG_RESOURCE + ": " + e.getMessage());
		}
	}
}
