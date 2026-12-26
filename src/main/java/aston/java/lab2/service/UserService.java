package aston.java.lab2.service;

import aston.java.lab2.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
	List<User> list();

	Optional<User> findById(long id);

	User create(String name, String email, Integer age);

	User update(long id, UserChanges changes);

	void delete(long id);
}
