package aston.java.lab2.support;

import aston.java.lab2.model.User;
import aston.java.lab2.service.UserChanges;
import aston.java.lab2.service.UserService;

import java.lang.reflect.Field;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class FakeUserService implements UserService {
	private final Map<Long, User> users = new LinkedHashMap<>();
	private long nextId = 1;
	private OffsetDateTime nextCreatedAt = OffsetDateTime.of(2026, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);

	@Override
	public List<User> list() {
		return new ArrayList<>(users.values());
	}

	@Override
	public Optional<User> findById(long id) {
		return Optional.ofNullable(users.get(id));
	}

	@Override
	public User create(String name, String email, Integer age) {
		final User user = new User(name, email, age);
		setField(user, "id", nextId++);
		setField(user, "createdAt", nextCreatedAt);
		nextCreatedAt = nextCreatedAt.plusSeconds(1);
		users.put(user.getId(), user);
		return user;
	}

	@Override
	public User update(long id, UserChanges changes) {
		final User user = users.get(id);
		if (user == null) {
			throw new NoSuchElementException("пользователь с id=" + id + " не найден");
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
		return user;
	}

	@Override
	public void delete(long id) {
		if (users.remove(id) == null) {
			throw new NoSuchElementException("пользователь с id=" + id + " не найден");
		}
	}

	private static void setField(User user, String name, Object value) {
		try {
			final Field field = User.class.getDeclaredField(name);
			field.setAccessible(true);
			field.set(user, value);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
