package aston.java.lab2.tx;

import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionTemplateTest {
	private final FakeHibernate hibernate = new FakeHibernate();
	private final TransactionTemplate template = new TransactionTemplate(hibernate::sessionFactory);

	@Test
	void readOnlyOperationCommitsAndConfiguresSession() {
		final String result = template.readOnly(session -> {
			assertTrue(hibernate.readOnlyHint);
			assertEquals(FlushMode.MANUAL, hibernate.flushMode);
			return "result";
		});

		assertEquals("result", result);
		assertEquals(1, hibernate.commits);
		assertEquals(0, hibernate.rollbackAttempts);
		assertTrue(hibernate.sessionClosed);
		assertFalse(hibernate.transactionActive);
	}

	@Test
	void writeOperationCommitsWithoutReadOnlyHints() {
		final String result = template.inTransaction(session -> {
			assertFalse(hibernate.readOnlyHint);
			assertNull(hibernate.flushMode);
			return "result";
		});

		assertEquals("result", result);
		assertEquals(1, hibernate.commits);
		assertEquals(0, hibernate.rollbackAttempts);
		assertTrue(hibernate.sessionClosed);
	}

	@Test
	void rollsBackAndRethrowsWhenCallbackFails() {
		final IllegalStateException failure = new IllegalStateException("operation failed");

		final IllegalStateException thrown = assertThrows(IllegalStateException.class,
			() -> template.inTransaction(session -> {
				throw failure;
			}));

		assertSame(failure, thrown);
		assertEquals(0, hibernate.commits);
		assertEquals(1, hibernate.rollbackAttempts);
		assertEquals(1, hibernate.successfulRollbacks);
		assertTrue(hibernate.sessionClosed);
	}

	@Test
	void rollsBackWhenCommitFails() {
		final IllegalStateException commitFailure = new IllegalStateException("commit failed");
		hibernate.commitFailure = commitFailure;

		final IllegalStateException thrown = assertThrows(IllegalStateException.class,
			() -> template.inTransaction(session -> "result"));

		assertSame(commitFailure, thrown);
		assertEquals(1, hibernate.commits);
		assertEquals(1, hibernate.rollbackAttempts);
		assertEquals(1, hibernate.successfulRollbacks);
		assertTrue(hibernate.sessionClosed);
	}

	@Test
	void attachesRollbackFailureAsSuppressedToOriginalException() {
		final IllegalStateException failure = new IllegalStateException("operation failed");
		final IllegalStateException rollbackFailure = new IllegalStateException("rollback failed");
		hibernate.rollbackFailure = rollbackFailure;

		final IllegalStateException thrown = assertThrows(IllegalStateException.class,
			() -> template.inTransaction(session -> {
				throw failure;
			}));

		assertSame(failure, thrown);
		assertEquals(1, hibernate.rollbackAttempts);
		assertEquals(0, hibernate.successfulRollbacks);
		assertTrue(Arrays.asList(thrown.getSuppressed()).contains(rollbackFailure));
		assertTrue(hibernate.sessionClosed);
	}

	@Test
	void doesNotRollbackAnAlreadyInactiveTransaction() {
		final IllegalStateException failure = new IllegalStateException("operation failed");

		assertThrows(IllegalStateException.class,
			() -> template.inTransaction(session -> {
				hibernate.transactionActive = false;
				throw failure;
			}));

		assertEquals(0, hibernate.rollbackAttempts);
		assertTrue(hibernate.sessionClosed);
	}

	private static final class FakeHibernate {
		boolean readOnlyHint;
		FlushMode flushMode;
		boolean sessionClosed;
		int commits;
		int rollbackAttempts;
		int successfulRollbacks;
		boolean transactionActive = true;
		RuntimeException commitFailure;
		RuntimeException rollbackFailure;

		SessionFactory sessionFactory() {
			final Transaction transaction = proxy(Transaction.class, (method, args) -> switch (method.getName()) {
				case "commit" -> {
					commits++;
					if (commitFailure != null) {
						throw commitFailure;
					}
					transactionActive = false;
					yield null;
				}
				case "rollback" -> {
					rollbackAttempts++;
					if (rollbackFailure != null) {
						throw rollbackFailure;
					}
					successfulRollbacks++;
					transactionActive = false;
					yield null;
				}
				case "isActive" -> transactionActive;
				default -> null;
			});

			final Session session = proxy(Session.class, (method, args) -> switch (method.getName()) {
				case "beginTransaction" -> transaction;
				case "close" -> {
					sessionClosed = true;
					yield null;
				}
				case "setDefaultReadOnly" -> {
					readOnlyHint = (Boolean) args[0];
					yield null;
				}
				case "setHibernateFlushMode" -> {
					flushMode = (FlushMode) args[0];
					yield null;
				}
				case "isOpen" -> !sessionClosed;
				default -> defaultValue(method.getReturnType());
			});

			return proxy(SessionFactory.class, (method, args) -> switch (method.getName()) {
				case "openSession" -> session;
				default -> defaultValue(method.getReturnType());
			});
		}
	}

	@FunctionalInterface
	private interface Invocation {
		Object invoke(java.lang.reflect.Method method, Object[] args) throws Throwable;
	}

	@SuppressWarnings("unchecked")
	private static <T> T proxy(Class<T> type, Invocation invocation) {
		return (T) Proxy.newProxyInstance(
			type.getClassLoader(),
			new Class<?>[]{type},
			(proxy, method, args) -> switch (method.getName()) {
				case "toString" -> "Fake" + type.getSimpleName();
				case "hashCode" -> System.identityHashCode(proxy);
				case "equals" -> proxy == args[0];
				default -> invocation.invoke(method, args);
			});
	}

	private static Object defaultValue(Class<?> type) {
		if (!type.isPrimitive()) {
			return null;
		}
		if (type == boolean.class) {
			return false;
		}
		if (type == long.class) {
			return 0L;
		}
		if (type == double.class) {
			return 0d;
		}
		if (type == float.class) {
			return 0f;
		}
		if (type == char.class) {
			return '\0';
		}
		if (type == byte.class) {
			return (byte) 0;
		}
		if (type == short.class) {
			return (short) 0;
		}
		return 0;
	}
}
