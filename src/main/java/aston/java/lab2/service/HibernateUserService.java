package aston.java.lab2.service;

import aston.java.lab2.config.SessionFactoryProvider;
import aston.java.lab2.dao.HibernateUserDao;
import aston.java.lab2.dao.UserDao;
import aston.java.lab2.model.User;
import aston.java.lab2.tx.TransactionTemplate;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.logging.Logger;

public final class HibernateUserService implements UserService {
	private static final Logger LOG = Logger.getLogger(HibernateUserService.class.getName());

	private final TransactionTemplate transactions;

	public HibernateUserService(SessionFactoryProvider sessionFactoryProvider) {
		this.transactions = new TransactionTemplate(sessionFactoryProvider);
	}

	@Override
	public List<User> list() {
		LOG.fine("Чтение списка пользователей");
		return transactions.readOnly(session -> new HibernateUserDao(session).findAll());
	}

	@Override
	public Optional<User> findById(long id) {
		LOG.fine(() -> "Поиск пользователя с id=" + id);
		return transactions.readOnly(session -> new HibernateUserDao(session).findById(id));
	}

	@Override
	public User create(String name, String email, Integer age) {
		final User user = transactions.inTransaction(session ->
			new HibernateUserDao(session).create(new User(name, email, age)));
		LOG.info(() -> "Создан пользователь с id=" + user.getId());
		return user;
	}

	@Override
	public User update(long id, UserChanges changes) {
		final User user = transactions.inTransaction(session -> {
			final UserDao dao = new HibernateUserDao(session);
			final User found = dao.findById(id).orElseThrow(() -> notFound(id));

			if (changes.name() != null) {
				found.setName(changes.name());
			}
			if (changes.email() != null) {
				found.setEmail(changes.email());
			}
			if (changes.ageSpecified()) {
				found.setAge(changes.age());
			}

			return dao.update(found);
		});
		LOG.info(() -> "Обновлён пользователь с id=" + id);
		return user;
	}

	@Override
	public void delete(long id) {
		transactions.inTransaction(session -> {
			final UserDao dao = new HibernateUserDao(session);
			final User user = dao.findById(id).orElseThrow(() -> notFound(id));
			dao.delete(user);
			return null;
		});
		LOG.info(() -> "Удалён пользователь с id=" + id);
	}

	private static NoSuchElementException notFound(long id) {
		return new NoSuchElementException("пользователь с id=" + id + " не найден");
	}
}
