package aston.java.lab2.command;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.NoSuchElementException;

public final class CommandDispatcher {
	private final CommandRegistry registry;
	private final PrintStream err;

	public CommandDispatcher(CommandRegistry registry, PrintStream err) {
		this.registry = registry;
		this.err = err;
	}

	public int dispatch(String[] tokens) {
		if (tokens.length == 0) {
			err.println("Ошибка: не указана команда. Введите help для просмотра списка команд.");
			return 2;
		}
		return dispatch(tokens[0], Arrays.copyOfRange(tokens, 1, tokens.length));
	}

	public int dispatch(String name, String[] args) {
		final Command command = registry.get(name);
		if (command == null) {
			err.println("Ошибка: неизвестная команда '" + name + "'. Введите help для просмотра списка команд.");
			return 2;
		}

		try {
			command.execute(args);
			return 0;
		} catch (IllegalArgumentException e) {
			err.println("Ошибка: " + messageOf(e));
			return 2;
		} catch (NoSuchElementException e) {
			err.println("Ошибка: " + messageOf(e));
			return 1;
		} catch (RuntimeException e) {
			err.println("Ошибка выполнения: " + messageOf(e));
			return 1;
		}
	}

	private static String messageOf(RuntimeException exception) {
		final String message = exception.getMessage();
		return message == null || message.isBlank()
			? exception.getClass().getSimpleName()
			: message;
	}
}
