package aston.java.lab2.command;

import aston.java.lab2.exception.CommandException;

import java.io.PrintStream;
import java.util.Map;

public final class HelpCommand implements Command {
	private static final String USAGE = "Использование: help [команда]";

	private final CommandRegistry registry;
	private final PrintStream out;

	public HelpCommand(CommandRegistry registry, PrintStream out) {
		this.registry = registry;
		this.out = out;
	}

	@Override
	public void execute(String... args) {
		if (args.length > 1) {
			throw new CommandException("неверное количество аргументов. " + USAGE);
		}

		if (args.length == 1) {
			final Command command = registry.get(args[0]);
			if (command == null) {
				throw new CommandException("неизвестная команда: " + args[0]);
			}
			out.println(command.help());
			return;
		}

		out.println("Доступные команды:");
		for (Map.Entry<String, Command> entry : registry.commands().entrySet()) {
			out.println("  " + firstLine(entry.getValue().help()));
		}
		out.println();
		out.println("В REPL также доступны: exit, quit - выйти из REPL.");
		out.println("Подробнее: help <команда>");
	}

	@Override
	public String help() {
		return "help [команда] - показать общую справку или справку по команде\n" + USAGE;
	}

	private static String firstLine(String text) {
		final int lineEnd = text.indexOf('\n');
		return lineEnd < 0 ? text : text.substring(0, lineEnd);
	}
}
