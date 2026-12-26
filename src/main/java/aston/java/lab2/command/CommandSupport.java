package aston.java.lab2.command;

final class CommandSupport {
	private CommandSupport() {
	}

	static void requireArgs(String[] args, int expected, String usage) {
		if (args.length != expected) {
			throw new IllegalArgumentException("неверное количество аргументов. " + usage);
		}
	}

	static long parseId(String value, String usage) {
		try {
			final long id = Long.parseLong(value);
			if (id <= 0) {
				throw new NumberFormatException("id must be positive");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("id должен быть положительным целым числом: " + value + ". " + usage);
		}
	}

	static int parseAge(String value, String usage) {
		try {
			final int age = Integer.parseInt(value);
			if (age < 0) {
				throw new NumberFormatException("age must be non-negative");
			}
			return age;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(
				"возраст должен быть неотрицательным целым числом: " + value + ". " + usage);
		}
	}

	static String requireNonBlank(String value, String field, String usage) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("поле '" + field + "' не может быть пустым. " + usage);
		}
		return value;
	}
}
