package aston.java.lab2;

import aston.java.lab2.command.CommandDispatcher;
import aston.java.lab2.command.CommandRegistry;
import aston.java.lab2.exception.DatabaseUnavailableException;
import aston.java.lab2.support.FakeUserService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandDispatcherTest {
	private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
	private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
	private final PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
	private final PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);

	private String err() {
		return errBytes.toString(StandardCharsets.UTF_8);
	}

	private CommandDispatcher dispatcher(FakeUserService service) {
		return new CommandDispatcher(Application.createRegistry(service, out), err);
	}

	@Test
	void missingUserReturnsOneAndFriendlyMessage() {
		final int exitCode = dispatcher(new FakeUserService()).dispatch(new String[]{"find", "42"});

		assertEquals(1, exitCode);
		assertTrue(err().contains("пользователь с id=42 не найден"));
	}

	@Test
	void databaseFailureReturnsOneAndFriendlyMessage() {
		final FakeUserService failingService = new FakeUserService() {
			@Override
			public java.util.List<aston.java.lab2.model.User> list() {
				throw new DatabaseUnavailableException("нет связи с БД", new RuntimeException("root cause"));
			}
		};

		final int exitCode = dispatcher(failingService).dispatch(new String[]{"list"});

		assertEquals(1, exitCode);
		assertTrue(err().contains("нет связи с БД"));
		assertTrue(!err().contains("root cause"));
	}

	@Test
	void invalidDomainDataReturnsTwo() {
		final FakeUserService service = new FakeUserService() {
			@Override
			public aston.java.lab2.model.User create(String name, String email, Integer age) {
				throw new aston.java.lab2.exception.InvalidUserDataException("некорректный email");
			}
		};

		final int exitCode = dispatcher(service).dispatch(
			new String[]{"create", "Ivan", "bad-email", "25"});

		assertEquals(2, exitCode);
		assertTrue(err().contains("некорректный email"));
	}

	@Test
	void unexpectedFailureReturnsOneWithoutLeakingDetails() {
		final FakeUserService failingService = new FakeUserService() {
			@Override
			public java.util.List<aston.java.lab2.model.User> list() {
				throw new IllegalStateException("internal root cause");
			}
		};

		final int exitCode = dispatcher(failingService).dispatch(new String[]{"list"});

		assertEquals(1, exitCode);
		assertTrue(err().contains("Внутренняя ошибка приложения"));
		assertTrue(!err().contains("internal root cause"));
	}
}
