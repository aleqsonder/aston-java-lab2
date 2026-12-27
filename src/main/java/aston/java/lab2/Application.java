package aston.java.lab2;

import aston.java.lab2.cli.Repl;
import aston.java.lab2.command.CommandDispatcher;
import aston.java.lab2.command.CommandRegistry;
import aston.java.lab2.command.CreateUserCommand;
import aston.java.lab2.command.DeleteUserCommand;
import aston.java.lab2.command.FindUserCommand;
import aston.java.lab2.command.HelpCommand;
import aston.java.lab2.command.ListUsersCommand;
import aston.java.lab2.command.UpdateUserCommand;
import aston.java.lab2.config.CredentialsResolution;
import aston.java.lab2.config.CredentialsResolver;
import aston.java.lab2.config.SessionFactoryProvider;
import aston.java.lab2.exception.ConfigurationException;
import aston.java.lab2.exception.PersistenceExceptionTranslator;
import aston.java.lab2.service.HibernateUserService;
import aston.java.lab2.service.UserService;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Application {
	private static final Logger LOG = Logger.getLogger(Application.class.getName());

	private final Map<String, String> environment;
	private final InputStream in;
	private final PrintStream out;
	private final PrintStream err;

	public Application(Map<String, String> environment, InputStream in, PrintStream out, PrintStream err) {
		this.environment = environment;
		this.in = in;
		this.out = out;
		this.err = err;
	}

	public int run(String[] args) {
		LOG.info("Запуск приложения");
		final boolean allowDefaultCredentials = args.length > 0 && "--default-creds".equals(args[0]);
		final String[] remaining = allowDefaultCredentials
			? Arrays.copyOfRange(args, 1, args.length)
			: args;

		final CredentialsResolution credentials;
		try {
			credentials = CredentialsResolver.resolve(environment, allowDefaultCredentials);
		} catch (ConfigurationException e) {
			err.println("Ошибка запуска: " + e.getMessage());
			LOG.log(Level.FINE, "Проверка переменных окружения завершилась ошибкой", e);
			return 1;
		}
		credentials.warnings().forEach(warning -> {
			err.println("Предупреждение: " + warning);
			LOG.info(() -> "Используется значение по умолчанию: " + warning);
		});

		final int exitCode;
		try (SessionFactoryProvider provider = new SessionFactoryProvider(credentials.overrides())) {
			final UserService userService = new HibernateUserService(provider);
			final CommandRegistry registry = createRegistry(userService, out);
			final CommandDispatcher dispatcher = new CommandDispatcher(registry, err);

			if (remaining.length == 0) {
				try {
					provider.get();
				} catch (RuntimeException e) {
					final RuntimeException translated = PersistenceExceptionTranslator.translate(e);
					err.println("Ошибка запуска: " + messageOf(translated));
					LOG.log(Level.FINE, "Не удалось инициализировать Hibernate", e);
					LOG.info("Приложение завершено с кодом 1");
					return 1;
				}
				final BufferedReader reader =
					new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				exitCode = new Repl(reader, out, err, dispatcher).run();
			} else {
				exitCode = dispatcher.dispatch(remaining[0], Arrays.copyOfRange(remaining, 1, remaining.length));
			}
		}
		LOG.info(() -> "Приложение завершено с кодом " + exitCode);
		return exitCode;
	}

	private static String messageOf(Throwable exception) {
		final String message = exception.getMessage();
		return message == null || message.isBlank()
			? exception.getClass().getSimpleName()
			: message;
	}

	static CommandRegistry createRegistry(UserService userService, PrintStream out) {
		final CommandRegistry registry = new CommandRegistry();
		registry.register("list", new ListUsersCommand(userService, out));
		registry.register("find", new FindUserCommand(userService, out));
		registry.register("create", new CreateUserCommand(userService, out));
		registry.register("update", new UpdateUserCommand(userService, out));
		registry.register("delete", new DeleteUserCommand(userService, out));
		registry.register("help", new HelpCommand(registry, out));
		return registry;
	}
}
