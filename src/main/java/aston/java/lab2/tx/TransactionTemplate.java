package aston.java.lab2.tx;

import aston.java.lab2.config.SessionFactoryProvider;
import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class TransactionTemplate {
	private static final Logger LOG = Logger.getLogger(TransactionTemplate.class.getName());

	private final Supplier<SessionFactory> sessionFactorySupplier;

	public TransactionTemplate(SessionFactoryProvider sessionFactoryProvider) {
		this(sessionFactoryProvider::get);
	}

	TransactionTemplate(Supplier<SessionFactory> sessionFactorySupplier) {
		this.sessionFactorySupplier = sessionFactorySupplier;
	}

	public <T> T readOnly(Function<? super Session, ? extends T> action) {
		return execute(true, action);
	}

	public <T> T inTransaction(Function<? super Session, ? extends T> action) {
		return execute(false, action);
	}

	private <T> T execute(boolean readOnly, Function<? super Session, ? extends T> action) {
		final SessionFactory sessionFactory = sessionFactorySupplier.get();
		try (Session session = sessionFactory.openSession()) {
			final Transaction transaction = session.beginTransaction();
			LOG.fine(() -> "Начата транзакция (readOnly=" + readOnly + ")");
			try {
				if (readOnly) {
					session.setDefaultReadOnly(true);
					session.setHibernateFlushMode(FlushMode.MANUAL);
				}
				final T result = action.apply(session);
				transaction.commit();
				LOG.fine(() -> "Транзакция зафиксирована (readOnly=" + readOnly + ")");
				return result;
			} catch (RuntimeException | Error e) {
				rollback(transaction, e);
				throw e;
			}
		}
	}

	private static void rollback(Transaction transaction, Throwable cause) {
		if (!transaction.isActive()) {
			LOG.fine("Транзакция уже неактивна, откат не требуется");
			return;
		}
		try {
			transaction.rollback();
			LOG.fine("Транзакция откатана");
		} catch (RuntimeException | Error rollbackFailure) {
			cause.addSuppressed(rollbackFailure);
			LOG.log(Level.WARNING, "Не удалось откатить транзакцию", rollbackFailure);
		}
	}
}
