package aston.java.lab2.command;

import aston.java.lab2.cli.UserPrinter;
import aston.java.lab2.model.User;
import aston.java.lab2.service.UserService;

import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;

public final class FindUserCommand implements Command {
	private static final String USAGE = "Использование: find <id>";

	private final UserService userService;
	private final PrintStream out;

	public FindUserCommand(UserService userService, PrintStream out) {
		this.userService = userService;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		CommandSupport.requireArgs(args, 1, USAGE);
		final long id = CommandSupport.parseId(args[0], USAGE);
		final User user = userService.findById(id)
			.orElseThrow(() -> new NoSuchElementException("пользователь с id=" + id + " не найден"));
		UserPrinter.printUsers(List.of(user), out);
	}

	@Override
	public String help() {
		return "find <id> - найти пользователя по id\n" + USAGE;
	}
}
