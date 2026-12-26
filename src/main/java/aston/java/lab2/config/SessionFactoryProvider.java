package aston.java.lab2.config;

import aston.java.lab2.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public final class SessionFactoryProvider implements AutoCloseable {
	private static final Logger LOG = Logger.getLogger(SessionFactoryProvider.class.getName());
	private static final String JDBC_URL = "jakarta.persistence.jdbc.url";
	private static final String JDBC_USER = "jakarta.persistence.jdbc.user";
	private static final String JDBC_PASSWORD = "jakarta.persistence.jdbc.password";

	private final JdbcOverrides overrides;
	private SessionFactory sessionFactory;

	public SessionFactoryProvider(JdbcOverrides overrides) {
		this.overrides = Objects.requireNonNull(overrides, "overrides");
	}

	public synchronized SessionFactory get() {
		if (sessionFactory == null) {
			sessionFactory = build();
		}
		return sessionFactory;
	}

	private SessionFactory build() {
		LOG.info("Инициализация SessionFactory");
		final Configuration configuration = new Configuration()
			.addAnnotatedClass(User.class);

		final List<String> overridden = new ArrayList<>();
		if (overrides.url() != null) {
			configuration.setProperty(JDBC_URL, overrides.url());
			overridden.add("url");
		}
		if (overrides.user() != null) {
			configuration.setProperty(JDBC_USER, overrides.user());
			overridden.add("user");
		}
		if (overrides.password() != null) {
			configuration.setProperty(JDBC_PASSWORD, overrides.password());
			overridden.add("password");
		}
		LOG.fine(() -> "Переопределённые параметры подключения: " + overridden);

		final long startedAt = System.nanoTime();
		final SessionFactory created = configuration.buildSessionFactory();
		final long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
		LOG.info(() -> "SessionFactory инициализирована за " + elapsedMillis + " мс");
		return created;
	}

	@Override
	public synchronized void close() {
		if (sessionFactory != null) {
			sessionFactory.close();
			sessionFactory = null;
			LOG.info("SessionFactory закрыта");
		}
	}
}
