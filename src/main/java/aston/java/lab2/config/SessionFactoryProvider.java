package aston.java.lab2.config;

import aston.java.lab2.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Objects;

public final class SessionFactoryProvider implements AutoCloseable {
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
		final Configuration configuration = new Configuration()
			.addAnnotatedClass(User.class);

		if (overrides.url() != null) {
			configuration.setProperty(JDBC_URL, overrides.url());
		}
		if (overrides.user() != null) {
			configuration.setProperty(JDBC_USER, overrides.user());
		}
		if (overrides.password() != null) {
			configuration.setProperty(JDBC_PASSWORD, overrides.password());
		}

		return configuration.buildSessionFactory();
	}

	@Override
	public synchronized void close() {
		if (sessionFactory != null) {
			sessionFactory.close();
			sessionFactory = null;
		}
	}
}
