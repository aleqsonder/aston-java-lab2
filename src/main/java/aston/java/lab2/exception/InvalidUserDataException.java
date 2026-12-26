package aston.java.lab2.exception;

import java.util.List;

public final class InvalidUserDataException extends DomainException {
	private final List<String> violations;

	public InvalidUserDataException(List<String> violations) {
		this(violations, null);
	}

	public InvalidUserDataException(List<String> violations, Throwable cause) {
		super(buildMessage(violations), cause);
		this.violations = List.copyOf(violations);
	}

	public InvalidUserDataException(String message) {
		this(List.of(message));
	}

	public List<String> violations() {
		return violations;
	}

	private static String buildMessage(List<String> violations) {
		final String details = violations.isEmpty()
			? "данные не прошли проверку"
			: String.join("; ", violations);
		return "некорректные данные пользователя: " + details;
	}
}
