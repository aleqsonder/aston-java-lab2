package aston.java.lab2.command;

import aston.java.lab2.cli.UserPrinter;
import aston.java.lab2.exception.CommandException;
import aston.java.lab2.model.User;
import aston.java.lab2.service.UserService;

import java.io.PrintStream;
import java.util.List;

public final class CreateUserCommand implements Command {
	private static final String USAGE = "Использование: create <name> <email> [age]";

	private final UserService userService;
	private final PrintStream out;

	public CreateUserCommand(UserService userService, PrintStream out) {
		this.userService = userService;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		if (args.length != 2 && args.length != 3) {
			throw new CommandException("неверное количество аргументов. " + USAGE);
		}

		final String name = CommandSupport.requireNonBlank(args[0], "name", USAGE);
		final String email = CommandSupport.requireNonBlank(args[1], "email", USAGE);
		final Integer age = args.length == 3 ? CommandSupport.parseAge(args[2], USAGE) : null;

		final User user = userService.create(name, email, age);
		out.println("Пользователь создан:");
		UserPrinter.printUsers(List.of(user), out);
	}

	@Override
	public String help() {
		return "create <name> <email> [age] - создать пользователя\n" + USAGE;
	}
}
