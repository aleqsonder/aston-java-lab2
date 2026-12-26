package aston.java.lab2.command;

import aston.java.lab2.cli.UserPrinter;
import aston.java.lab2.model.User;
import aston.java.lab2.service.UserChanges;
import aston.java.lab2.service.UserService;

import java.io.PrintStream;
import java.util.List;

public final class UpdateUserCommand implements Command {
	private static final String USAGE =
		"Использование: update <id> [--name <name>] [--email <email>] [--age <age|none>]";

	private final UserService userService;
	private final PrintStream out;

	public UpdateUserCommand(UserService userService, PrintStream out) {
		this.userService = userService;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		if (args.length < 2) {
			throw new IllegalArgumentException("не указаны id или изменяемые поля. " + USAGE);
		}

		final long id = CommandSupport.parseId(args[0], USAGE);
		String name = null;
		String email = null;
		Integer age = null;
		boolean ageSpecified = false;
		boolean nameSpecified = false;
		boolean emailSpecified = false;

		for (int i = 1; i < args.length; i += 2) {
			final String option = args[i];
			if (i + 1 >= args.length) {
				throw new IllegalArgumentException("не указано значение для " + option + ". " + USAGE);
			}
			final String value = args[i + 1];

			switch (option) {
				case "--name" -> {
					if (nameSpecified) {
						throw new IllegalArgumentException("параметр --name указан повторно. " + USAGE);
					}
					name = CommandSupport.requireNonBlank(value, "name", USAGE);
					nameSpecified = true;
				}
				case "--email" -> {
					if (emailSpecified) {
						throw new IllegalArgumentException("параметр --email указан повторно. " + USAGE);
					}
					email = CommandSupport.requireNonBlank(value, "email", USAGE);
					emailSpecified = true;
				}
				case "--age" -> {
					if (ageSpecified) {
						throw new IllegalArgumentException("параметр --age указан повторно. " + USAGE);
					}
					age = "none".equalsIgnoreCase(value) ? null : CommandSupport.parseAge(value, USAGE);
					ageSpecified = true;
				}
				default -> throw new IllegalArgumentException("неизвестный параметр: " + option + ". " + USAGE);
			}
		}

		if (!nameSpecified && !emailSpecified && !ageSpecified) {
			throw new IllegalArgumentException("не указано ни одного изменяемого поля. " + USAGE);
		}

		final User user = userService.update(id, new UserChanges(name, email, age, ageSpecified));
		out.println("Пользователь обновлён:");
		UserPrinter.printUsers(List.of(user), out);
	}

	@Override
	public String help() {
		return "update <id> [--name <name>] [--email <email>] [--age <age|none>] - изменить пользователя\n"
			+ USAGE
			+ "\n--age none очищает возраст";
	}
}
