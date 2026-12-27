package aston.java.lab2.command;

import aston.java.lab2.exception.ApplicationException;
import aston.java.lab2.exception.CommandException;
import aston.java.lab2.exception.InvalidUserDataException;
import aston.java.lab2.exception.PersistenceExceptionTranslator;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class CommandDispatcher {
	private static final Logger LOG = Logger.getLogger(CommandDispatcher.class.getName());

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
			LOG.fine(() -> "Неизвестная команда: " + name);
			return 2;
		}

		LOG.info(() -> "Выполнение команды: " + name);
		try {
			command.execute(args);
			LOG.fine(() -> "Команда выполнена: " + name);
			return 0;
		} catch (CommandException | InvalidUserDataException e) {
			err.println("Ошибка: " + messageOf(e));
			LOG.log(Level.FINE, "Ошибка в данных или аргументах команды " + name, e);
			return 2;
		} catch (ApplicationException e) {
			err.println("Ошибка: " + messageOf(e));
			LOG.log(Level.FINE, "Команда " + name + " завершилась ошибкой", e);
			return 1;
		} catch (RuntimeException e) {
			final RuntimeException translated = PersistenceExceptionTranslator.translate(e);
			if (translated instanceof ApplicationException applicationException) {
				if (applicationException instanceof CommandException
					|| applicationException instanceof InvalidUserDataException) {
					err.println("Ошибка: " + messageOf(applicationException));
					LOG.log(Level.FINE, "Ошибка в данных или аргументах команды " + name, e);
					return 2;
				}
				err.println("Ошибка: " + messageOf(applicationException));
				LOG.log(Level.FINE, "Команда " + name + " завершилась ошибкой", e);
				return 1;
			}
			err.println("Внутренняя ошибка приложения. Подробности записаны в журнал.");
			LOG.log(Level.SEVERE, "Непредвиденная ошибка при выполнении команды " + name, e);
			return 1;
		}
	}

	private static String messageOf(Throwable exception) {
		final String message = exception.getMessage();
		return message == null || message.isBlank()
			? exception.getClass().getSimpleName()
			: message;
	}
}
