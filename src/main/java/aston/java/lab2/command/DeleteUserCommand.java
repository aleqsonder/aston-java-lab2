package aston.java.lab2.command;

import aston.java.lab2.service.UserService;

import java.io.PrintStream;

public final class DeleteUserCommand implements Command {
	private static final String USAGE = "Использование: delete <id>";

	private final UserService userService;
	private final PrintStream out;

	public DeleteUserCommand(UserService userService, PrintStream out) {
		this.userService = userService;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		CommandSupport.requireArgs(args, 1, USAGE);
		final long id = CommandSupport.parseId(args[0], USAGE);
		userService.delete(id);
		out.println("Пользователь с id=" + id + " удалён.");
	}

	@Override
	public String help() {
		return "delete <id> - удалить пользователя\n" + USAGE;
	}
}
