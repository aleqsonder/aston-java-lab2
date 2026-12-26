package aston.java.lab2.config;

import aston.java.lab2.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CredentialsResolverTest {
	private static Map<String, String> fullEnvironment() {
		final Map<String, String> environment = new HashMap<>();
		environment.put("DB_URL", "jdbc:postgresql://db:5432/custom");
		environment.put("DB_USER", "custom_user");
		environment.put("DB_PASSWORD", "custom_password");
		return environment;
	}

	@Test
	void overridesAllValuesWhenEnvironmentIsComplete() {
		final CredentialsResolution resolution = CredentialsResolver.resolve(fullEnvironment(), false);

		assertEquals("jdbc:postgresql://db:5432/custom", resolution.overrides().url());
		assertEquals("custom_user", resolution.overrides().user());
		assertEquals("custom_password", resolution.overrides().password());
		assertTrue(resolution.warnings().isEmpty());
	}

	@Test
	void failsWithoutFlagWhenAnyVariableIsMissing() {
		final Map<String, String> environment = fullEnvironment();
		environment.remove("DB_PASSWORD");

		final ConfigurationException exception = assertThrows(ConfigurationException.class,
			() -> CredentialsResolver.resolve(environment, false));

		assertTrue(exception.getMessage().contains("DB_PASSWORD"));
		assertFalse(exception.getMessage().contains("custom_password"));
	}

	@Test
	void failsWhenVariableIsEmptyOrBlank() {
		final Map<String, String> environment = fullEnvironment();
		environment.put("DB_URL", "");
		environment.put("DB_USER", "   ");

		final ConfigurationException exception = assertThrows(ConfigurationException.class,
			() -> CredentialsResolver.resolve(environment, false));

		assertTrue(exception.getMessage().contains("DB_URL"));
		assertTrue(exception.getMessage().contains("DB_USER"));
	}

	@Test
	void warnsAndKeepsDefaultsForMissingVariablesWithFlag() {
		final Map<String, String> environment = fullEnvironment();
		environment.remove("DB_USER");
		environment.put("DB_PASSWORD", "");

		final CredentialsResolution resolution = CredentialsResolver.resolve(environment, true);

		assertEquals("jdbc:postgresql://db:5432/custom", resolution.overrides().url());
		assertNull(resolution.overrides().user());
		assertNull(resolution.overrides().password());
		assertEquals(2, resolution.warnings().size());
		assertTrue(resolution.warnings().get(0).contains("DB_USER"));
		assertTrue(resolution.warnings().get(1).contains("DB_PASSWORD"));
	}

	@Test
	void toStringDoesNotExposePassword() {
		final JdbcOverrides overrides = new JdbcOverrides("jdbc:postgresql://localhost/lab2", "lab2", "secret");

		assertFalse(overrides.toString().contains("secret"));
	}
}
