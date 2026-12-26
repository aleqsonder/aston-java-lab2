package aston.java.lab2.service;

import aston.java.lab2.config.SessionFactoryProvider;
import aston.java.lab2.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.logging.Logger;

public final class HibernateUserService implements UserService {
	private static final Logger LOG = Logger.getLogger(HibernateUserService.class.getName());

	private final SessionFactoryProvider sessionFactoryProvider;

	public HibernateUserService(SessionFactoryProvider sessionFactoryProvider) {
		this.sessionFactoryProvider = sessionFactoryProvider;
	}

	@Override
	public List<User> list() {
		LOG.fine("Чтение списка пользователей");
		try (Session session = sessionFactory().openSession()) {
			return session.createQuery("from User order by id", User.class)
				.getResultList();
		}
	}

	@Override
	public Optional<User> findById(long id) {
		LOG.fine(() -> "Поиск пользователя с id=" + id);
		try (Session session = sessionFactory().openSession()) {
			return Optional.ofNullable(session.find(User.class, id));
		}
	}

	@Override
	public User create(String name, String email, Integer age) {
		final User user = sessionFactory().fromTransaction(session -> {
			final User created = new User(name, email, age);
			session.persist(created);
			session.flush();
			session.refresh(created);
			return created;
		});
		LOG.info(() -> "Создан пользователь с id=" + user.getId());
		return user;
	}

	@Override
	public User update(long id, UserChanges changes) {
		final User user = sessionFactory().fromTransaction(session -> {
			final User found = session.find(User.class, id);
			if (found == null) {
				throw notFound(id);
			}

			if (changes.name() != null) {
				found.setName(changes.name());
			}
			if (changes.email() != null) {
				found.setEmail(changes.email());
			}
			if (changes.ageSpecified()) {
				found.setAge(changes.age());
			}

			session.flush();
			return found;
		});
		LOG.info(() -> "Обновлён пользователь с id=" + id);
		return user;
	}

	@Override
	public void delete(long id) {
		sessionFactory().inTransaction(session -> {
			final User user = session.find(User.class, id);
			if (user == null) {
				throw notFound(id);
			}
			session.remove(user);
		});
		LOG.info(() -> "Удалён пользователь с id=" + id);
	}

	private SessionFactory sessionFactory() {
		return sessionFactoryProvider.get();
	}

	private static NoSuchElementException notFound(long id) {
		return new NoSuchElementException("пользователь с id=" + id + " не найден");
	}
}
