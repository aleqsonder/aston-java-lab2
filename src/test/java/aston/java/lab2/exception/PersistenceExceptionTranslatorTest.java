package aston.java.lab2.exception;

import aston.java.lab2.model.User;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.hibernate.HibernateException;
import org.hibernate.PessimisticLockException;
import org.hibernate.exception.GenericJDBCException;
import org.hibernate.exception.JDBCConnectionException;
import org.hibernate.exception.SQLGrammarException;
import org.hibernate.tool.schema.spi.SchemaManagementException;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceExceptionTranslatorTest {
	@Test
	void translatesUniqueViolationIntoDuplicateEmail() {
		final RuntimeException exception = new org.hibernate.exception.ConstraintViolationException(
			"duplicate", new SQLException("duplicate key", "23505"), "insert");

		final RuntimeException translated = PersistenceExceptionTranslator.translate(exception);

		assertInstanceOf(DuplicateEmailException.class, translated);
		assertSame(exception, translated.getCause());
	}

	@Test
	void findsSqlStateInNestedCause() {
		final RuntimeException exception = new HibernateException(
			"wrapper", new SQLException("duplicate key", "23505"));

		assertInstanceOf(DuplicateEmailException.class, PersistenceExceptionTranslator.translate(exception));
	}

	@Test
	void translatesCheckAndNotNullViolationsIntoInvalidData() {
		assertInstanceOf(InvalidUserDataException.class, PersistenceExceptionTranslator.translate(
			new GenericJDBCException("check", new SQLException("check", "23514"))));
		assertInstanceOf(InvalidUserDataException.class, PersistenceExceptionTranslator.translate(
			new GenericJDBCException("null", new SQLException("null", "23502"))));
	}

	@Test
	void translatesConnectionAndAuthenticationFailures() {
		final RuntimeException connectionFailure = new JDBCConnectionException(
			"connection", new SQLException("refused", "08006"));
		final RuntimeException authenticationFailure = new JDBCConnectionException(
			"authentication", new SQLException("password", "28P01"));

		assertInstanceOf(DatabaseUnavailableException.class,
			PersistenceExceptionTranslator.translate(connectionFailure));
		assertInstanceOf(DatabaseAuthenticationException.class,
			PersistenceExceptionTranslator.translate(authenticationFailure));
	}

	@Test
	void translatesSchemaFailures() {
		assertInstanceOf(SchemaMismatchException.class, PersistenceExceptionTranslator.translate(
			new SchemaManagementException("missing table")));
		assertInstanceOf(SchemaMismatchException.class, PersistenceExceptionTranslator.translate(
			new SQLGrammarException("undefined table", new SQLException("undefined", "42P01"))));
	}

	@Test
	void translatesOtherHibernateFailuresIntoDataAccess() {
		assertInstanceOf(DataAccessException.class, PersistenceExceptionTranslator.translate(
			new GenericJDBCException("other", new SQLException("other", "99999"))));
		assertInstanceOf(DataAccessException.class, PersistenceExceptionTranslator.translate(
			new HibernateException("unexpected")));
	}

	@Test
	void translatesLockFailureIntoDataAccessWithRetryAdvice() {
		final RuntimeException exception = new PessimisticLockException(
			"lock", new SQLException("deadlock", "40P01"));

		final RuntimeException translated = PersistenceExceptionTranslator.translate(exception);

		assertInstanceOf(DataAccessException.class, translated);
		assertTrue(translated.getMessage().contains("повторите попытку"));
	}

	@Test
	void translatesBeanValidationFailureIntoInvalidUserData() {
		final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
		final Set<ConstraintViolation<User>> violations =
			validator.validate(new User("", "not-an-email", -1));
		final RuntimeException exception = new ConstraintViolationException(violations);

		final RuntimeException translated = PersistenceExceptionTranslator.translate(exception);

		assertInstanceOf(InvalidUserDataException.class, translated);
		assertTrue(translated.getMessage().contains("имя обязательно"));
		assertTrue(translated.getMessage().contains("некорректный email"));
		assertTrue(translated.getMessage().contains("возраст не может быть отрицательным"));
	}

	@Test
	void returnsExistingApplicationExceptionUnchanged() {
		final UserNotFoundException exception = new UserNotFoundException(42);

		assertSame(exception, PersistenceExceptionTranslator.translate(exception));
	}

	@Test
	void returnsUnknownRuntimeExceptionUnchanged() {
		final IllegalStateException exception = new IllegalStateException("bug");

		assertSame(exception, PersistenceExceptionTranslator.translate(exception));
	}
}
