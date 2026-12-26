package aston.java.lab2.config;

import aston.java.lab2.exception.ConfigurationException;

import java.util.List;
import java.util.Map;

public final class CredentialsResolver {
	public static final String DB_URL = "DB_URL";
	public static final String DB_USER = "DB_USER";
	public static final String DB_PASSWORD = "DB_PASSWORD";

	private static final List<String> REQUIRED = List.of(DB_URL, DB_USER, DB_PASSWORD);

	private CredentialsResolver() {
	}

	public static CredentialsResolution resolve(Map<String, String> environment, boolean allowDefaults) {
		final List<String> missing = REQUIRED.stream()
			.filter(name -> !hasValue(environment.get(name)))
			.toList();

		if (!missing.isEmpty() && !allowDefaults) {
			throw new ConfigurationException(
				"не заданы переменные окружения: " + String.join(", ", missing)
					+ ". Задайте их или запустите программу с флагом --default-creds");
		}

		final List<String> warnings = missing.stream()
			.map(name -> "переменная окружения " + name
				+ " не задана; используется значение по умолчанию из hibernate.properties")
			.toList();

		return new CredentialsResolution(
			new JdbcOverrides(
				valueOrNull(environment, DB_URL),
				valueOrNull(environment, DB_USER),
				valueOrNull(environment, DB_PASSWORD)),
			warnings);
	}

	private static boolean hasValue(String value) {
		return value != null && !value.isBlank();
	}

	private static String valueOrNull(Map<String, String> environment, String name) {
		final String value = environment.get(name);
		return hasValue(value) ? value : null;
	}
}
