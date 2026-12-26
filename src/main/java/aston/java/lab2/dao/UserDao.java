package aston.java.lab2.dao;

import aston.java.lab2.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
	List<User> findAll();

	Optional<User> findById(long id);

	User create(User user);

	User update(User user);

	void delete(User user);
}
