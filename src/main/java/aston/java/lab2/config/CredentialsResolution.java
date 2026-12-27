package aston.java.lab2.config;

import java.util.List;

public record CredentialsResolution(JdbcOverrides overrides, List<String> warnings) {
	public CredentialsResolution {
		warnings = List.copyOf(warnings);
	}
}
