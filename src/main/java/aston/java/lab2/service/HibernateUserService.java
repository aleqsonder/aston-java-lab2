package aston.java.lab2.service;

import aston.java.lab2.config.SessionFactoryProvider;
import aston.java.lab2.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class HibernateUserService implements UserService {
	private final SessionFactoryProvider sessionFactoryProvider;

	public HibernateUserService(SessionFactoryProvider sessionFactoryProvider) {
		this.sessionFactoryProvider = sessionFactoryProvider;
	}

	@Override
	public List<User> list() {
		try (Session session = sessionFactory().openSession()) {
			return session.createQuery("from User order by id", User.class)
				.getResultList();
		}
	}

	@Override
	public Optional<User> findById(long id) {
		try (Session session = sessionFactory().openSession()) {
			return Optional.ofNullable(session.find(User.class, id));
		}
	}

	@Override
	public User create(String name, String email, Integer age) {
		return sessionFactory().fromTransaction(session -> {
			final User user = new User(name, email, age);
			session.persist(user);
			session.flush();
			session.refresh(user);
			return user;
		});
	}

	@Override
	public User update(long id, UserChanges changes) {
		return sessionFactory().fromTransaction(session -> {
			final User user = session.find(User.class, id);
			if (user == null) {
				throw notFound(id);
			}

			if (changes.name() != null) {
				user.setName(changes.name());
			}
			if (changes.email() != null) {
				user.setEmail(changes.email());
			}
			if (changes.ageSpecified()) {
				user.setAge(changes.age());
			}

			session.flush();
			return user;
		});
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
	}

	private SessionFactory sessionFactory() {
		return sessionFactoryProvider.get();
	}

	private static NoSuchElementException notFound(long id) {
		return new NoSuchElementException("пользователь с id=" + id + " не найден");
	}
}
