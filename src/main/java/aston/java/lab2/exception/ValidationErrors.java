package aston.java.lab2.exception;

import jakarta.validation.ConstraintViolation;

import java.util.List;
import java.util.Set;

public final class ValidationErrors {
	private ValidationErrors() {
	}

	public static List<String> describe(Set<? extends ConstraintViolation<?>> violations) {
		return violations.stream()
			.map(violation -> {
				final String path = violation.getPropertyPath().toString();
				return path.isBlank() ? violation.getMessage() : path + ": " + violation.getMessage();
			})
			.sorted()
			.toList();
	}
}
