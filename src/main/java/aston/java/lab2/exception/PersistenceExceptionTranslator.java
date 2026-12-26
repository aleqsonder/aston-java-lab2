package aston.java.lab2.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.HibernateException;
import org.hibernate.JDBCException;
import org.hibernate.PessimisticLockException;
import org.hibernate.PropertyValueException;
import org.hibernate.StaleStateException;
import org.hibernate.exception.JDBCConnectionException;
import org.hibernate.exception.LockAcquisitionException;
import org.hibernate.exception.SQLGrammarException;
import org.hibernate.tool.schema.spi.SchemaManagementException;

import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class PersistenceExceptionTranslator {
	private PersistenceExceptionTranslator() {
	}

	public static RuntimeException translate(RuntimeException exception) {
		if (exception instanceof ApplicationException) {
			return exception;
		}

		final ConstraintViolationException validationFailure =
			findCause(exception, ConstraintViolationException.class);
		if (validationFailure != null) {
			return new InvalidUserDataException(
				ValidationErrors.describe(validationFailure.getConstraintViolations()), exception);
		}

		if (hasCause(exception, PropertyValueException.class)) {
			return new InvalidUserDataException(List.of("не заполнено обязательное поле"), exception);
		}

		final String sqlState = sqlState(exception);
		if (sqlState != null) {
			switch (sqlState) {
				case "23505":
					return new DuplicateEmailException(exception);
				case "23502":
					return new InvalidUserDataException(List.of("не заполнено обязательное поле"), exception);
				case "23503":
					return new InvalidUserDataException(List.of("нарушена ссылочная целостность данных"), exception);
				case "23514":
					return new InvalidUserDataException(
						List.of("значение не соответствует ограничению базы данных"), exception);
				case "22001":
					return new InvalidUserDataException(List.of("слишком длинное значение поля"), exception);
				case "3D000":
					return new DatabaseUnavailableException(
						"база данных не найдена; проверьте параметр DB_URL", exception);
				case "42P01":
				case "42703":
					return schemaMismatch(exception);
				default:
					break;
			}
			if (sqlState.startsWith("28")) {
				return new DatabaseAuthenticationException(
					"не удалось подключиться к базе данных PostgreSQL: проверьте DB_USER и DB_PASSWORD",
					exception);
			}
			if (sqlState.startsWith("08") || "57P03".equals(sqlState)) {
				return databaseUnavailable(exception);
			}
			if ("40001".equals(sqlState) || "40P01".equals(sqlState)) {
				return concurrencyConflict(exception);
			}
		}

		if (hasCause(exception, SchemaManagementException.class)
			|| hasCause(exception, SQLGrammarException.class)) {
			return schemaMismatch(exception);
		}
		if (hasCause(exception, LockAcquisitionException.class)
			|| hasCause(exception, PessimisticLockException.class)
			|| hasCause(exception, StaleStateException.class)
			|| hasCause(exception, OptimisticLockException.class)) {
			return concurrencyConflict(exception);
		}
		if (hasCause(exception, JDBCConnectionException.class)) {
			return databaseUnavailable(exception);
		}
		if (hasCause(exception, HibernateException.class)
			|| hasCause(exception, SQLException.class)
			|| hasCause(exception, jakarta.persistence.PersistenceException.class)) {
			return new DataAccessException(exception);
		}

		return exception;
	}

	private static DatabaseUnavailableException databaseUnavailable(Throwable cause) {
		return new DatabaseUnavailableException(
			"не удалось подключиться к базе данных PostgreSQL; проверьте доступность сервера и параметр DB_URL",
			cause);
	}

	private static SchemaMismatchException schemaMismatch(Throwable cause) {
		return new SchemaMismatchException(
			"схема базы данных не соответствует сущностям приложения; проверьте инициализацию БД", cause);
	}

	private static DataAccessException concurrencyConflict(Throwable cause) {
		return new DataAccessException(
			"не удалось выполнить операцию из-за конфликта параллельного доступа; повторите попытку", cause);
	}

	private static boolean hasCause(Throwable throwable, Class<? extends Throwable> type) {
		return findCause(throwable, type) != null;
	}

	private static <T extends Throwable> T findCause(Throwable throwable, Class<T> type) {
		final Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Throwable current = throwable; current != null && seen.add(current); current = current.getCause()) {
			if (type.isInstance(current)) {
				return type.cast(current);
			}
		}
		return null;
	}

	private static String sqlState(Throwable throwable) {
		final Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Throwable current = throwable; current != null && seen.add(current); current = current.getCause()) {
			if (current instanceof JDBCException jdbcException && jdbcException.getSQLState() != null) {
				return jdbcException.getSQLState();
			}
			if (current instanceof SQLException sqlException && sqlException.getSQLState() != null) {
				return sqlException.getSQLState();
			}
		}
		return null;
	}
}
