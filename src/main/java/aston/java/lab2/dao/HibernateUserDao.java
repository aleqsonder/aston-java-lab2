package aston.java.lab2.dao;

import aston.java.lab2.model.User;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public final class HibernateUserDao implements UserDao {
	private final Session session;

	public HibernateUserDao(Session session) {
		this.session = session;
	}

	@Override
	public List<User> findAll() {
		return session.createQuery("from User order by id", User.class)
			.getResultList();
	}

	@Override
	public Optional<User> findById(long id) {
		return Optional.ofNullable(session.find(User.class, id));
	}

	@Override
	public User create(User user) {
		session.persist(user);
		session.flush();
		session.refresh(user);
		return user;
	}

	@Override
	public User update(User user) {
		session.flush();
		return user;
	}

	@Override
	public void delete(User user) {
		session.remove(user);
	}
}
