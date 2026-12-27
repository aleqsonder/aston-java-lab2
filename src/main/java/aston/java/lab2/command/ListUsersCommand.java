package aston.java.lab2.command;

import aston.java.lab2.cli.UserPrinter;
import aston.java.lab2.service.UserService;

import java.io.PrintStream;

public final class ListUsersCommand implements Command {
	private static final String USAGE = "Использование: list";

	private final UserService userService;
	private final PrintStream out;

	public ListUsersCommand(UserService userService, PrintStream out) {
		this.userService = userService;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		CommandSupport.requireArgs(args, 0, USAGE);
		UserPrinter.printUsers(userService.list(), out);
	}

	@Override
	public String help() {
		return "list - показать всех пользователей\n" + USAGE;
	}
}
