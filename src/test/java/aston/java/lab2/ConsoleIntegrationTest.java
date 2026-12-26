package aston.java.lab2;

import aston.java.lab2.cli.Repl;
import aston.java.lab2.command.CommandDispatcher;
import aston.java.lab2.command.CommandRegistry;
import aston.java.lab2.support.FakeUserService;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleIntegrationTest {
	private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
	private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
	private final PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
	private final PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);

	private String out() {
		return outBytes.toString(StandardCharsets.UTF_8);
	}

	private String err() {
		return errBytes.toString(StandardCharsets.UTF_8);
	}

	@Test
	void missingCredentialsStopStartupBeforeAnyCommand() {
		final Application application = new Application(
			Map.of(), new ByteArrayInputStream(new byte[0]), out, err);

		final int exitCode = application.run(new String[]{"help"});

		assertEquals(1, exitCode);
		assertTrue(err().contains("DB_URL"));
		assertTrue(err().contains("DB_USER"));
		assertTrue(err().contains("DB_PASSWORD"));
		assertTrue(err().contains("--default-creds"));
		assertEquals("", out());
	}

	@Test
	void defaultCredsFlagTurnsMissingVariablesIntoWarnings() {
		final Application application = new Application(
			Map.of(), new ByteArrayInputStream(new byte[0]), out, err);

		final int exitCode = application.run(new String[]{"--default-creds", "help"});

		assertEquals(0, exitCode);
		assertTrue(err().contains("Предупреждение"));
		assertTrue(err().contains("DB_PASSWORD"));
		assertTrue(out().contains("create <name> <email> [age]"));
		assertFalse(err().contains("jdbc:postgresql"));
	}

	@Test
	void helpDoesNotRequireDatabaseStartup() {
		final Application application = new Application(
			Map.of("DB_URL", "jdbc:postgresql://unused/db", "DB_USER", "user", "DB_PASSWORD", "password"),
			new ByteArrayInputStream(new byte[0]), out, err);
		// No database exists at this URL; help still succeeds because SessionFactory is lazy.

		final int exitCode = application.run(new String[]{"help", "create"});

		assertEquals(0, exitCode);
		assertTrue(out().contains("create <name> <email> [age]"));
		assertEquals("", err());
	}

	@Test
	void singleCommandUsesPositionalCreateAndReturnsUsageError() {
		final FakeUserService service = new FakeUserService();
		final CommandRegistry registry = Application.createRegistry(service, out);
		final CommandDispatcher dispatcher = new CommandDispatcher(registry, err);

		final int badCode = dispatcher.dispatch(new String[]{"create", "Alice"});
		final int goodCode = dispatcher.dispatch(
			new String[]{"create", "Ivan Petrov", "ivan@example.com", "25"});

		assertEquals(2, badCode);
		assertEquals(0, goodCode);
		assertTrue(err().contains("create <name> <email> [age]"));
		assertTrue(out().contains("Ivan Petrov"));
		assertTrue(out().contains("ivan@example.com"));
		assertEquals("25", service.list().get(0).getAge().toString());
	}

	@Test
	void replExecutesSeveralCommandsAndKeepsRunningAfterErrors() {
		final FakeUserService service = new FakeUserService();
		final CommandRegistry registry = Application.createRegistry(service, out);
		final CommandDispatcher dispatcher = new CommandDispatcher(registry, err);
		final var input = new BufferedReader(new StringReader(String.join("\n",
			"create \"Ivan Petrov\" ivan@example.com 25",
			"unknown-command",
			"update 1 --age none --email new@example.com",
			"list",
			"delete 1",
			"help",
			"exit"
		)));
		final Repl repl = new Repl(input, out, err, dispatcher);

		final int exitCode = repl.run();

		assertEquals(0, exitCode);
		assertTrue(out().contains("Пользователь создан:"));
		assertTrue(out().contains("Пользователь обновлён:"));
		assertTrue(out().contains("CREATED_AT"));
		assertTrue(out().contains("new@example.com"));
		assertTrue(out().contains("Пользователь с id=1 удалён."));
		assertTrue(out().contains("Доступные команды:"));
		assertTrue(err().contains("неизвестная команда 'unknown-command'"));
		assertEquals(7, countOccurrences(out(), "lab2> "));
	}

	@Test
	void replExitsOnEofAndIgnoresBlankLines() {
		final FakeUserService service = new FakeUserService();
		final CommandRegistry registry = Application.createRegistry(service, out);
		final CommandDispatcher dispatcher = new CommandDispatcher(registry, err);
		final Repl repl = new Repl(new BufferedReader(new StringReader("\n   \n")), out, err, dispatcher);

		assertEquals(0, repl.run());
		assertEquals("", err());
	}

	@Test
	void replRejectsExitWithArgumentsAndUnclosedQuotes() {
		final FakeUserService service = new FakeUserService();
		final CommandRegistry registry = Application.createRegistry(service, out);
		final CommandDispatcher dispatcher = new CommandDispatcher(registry, err);
		final Repl repl = new Repl(new BufferedReader(new StringReader(String.join("\n",
			"exit now",
			"create \"Ivan",
			"quit"
		))), out, err, dispatcher);

		assertEquals(0, repl.run());
		assertTrue(err().contains("не принимает аргументов"));
		assertTrue(err().contains("незакрытая кавычка"));
	}

	private static int countOccurrences(String text, String part) {
		int count = 0;
		int index = 0;
		while ((index = text.indexOf(part, index)) >= 0) {
			count++;
			index += part.length();
		}
		return count;
	}
}
