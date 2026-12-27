package aston.java.lab2.service;

import aston.java.lab2.config.SessionFactoryProvider;
import aston.java.lab2.dao.HibernateUserDao;
import aston.java.lab2.dao.UserDao;
import aston.java.lab2.exception.InvalidUserDataException;
import aston.java.lab2.exception.PersistenceExceptionTranslator;
import aston.java.lab2.exception.UserNotFoundException;
import aston.java.lab2.exception.ValidationErrors;
import aston.java.lab2.model.User;
import aston.java.lab2.tx.TransactionTemplate;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.logging.Logger;

public final class HibernateUserService implements UserService {
	private static final Logger LOG = Logger.getLogger(HibernateUserService.class.getName());
	private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

	private final TransactionTemplate transactions;

	public HibernateUserService(SessionFactoryProvider sessionFactoryProvider) {
		this.transactions = new TransactionTemplate(sessionFactoryProvider);
	}

	@Override
	public List<User> list() {
		LOG.fine("Чтение списка пользователей");
		return translate(() -> transactions.readOnly(session -> new HibernateUserDao(session).findAll()));
	}

	@Override
	public Optional<User> findById(long id) {
		LOG.fine(() -> "Поиск пользователя с id=" + id);
		return translate(() -> transactions.readOnly(session -> new HibernateUserDao(session).findById(id)));
	}

	@Override
	public User create(String name, String email, Integer age) {
		final User candidate = new User(name, email, age);
		validate(candidate);

		final User user = translate(() -> transactions.inTransaction(session ->
			new HibernateUserDao(session).create(candidate)));
		LOG.info(() -> "Создан пользователь с id=" + user.getId());
		return user;
	}

	@Override
	public User update(long id, UserChanges changes) {
		final User user = translate(() -> transactions.inTransaction(session -> {
			final UserDao dao = new HibernateUserDao(session);
			final User found = dao.findById(id).orElseThrow(() -> new UserNotFoundException(id));

			if (changes.name() != null) {
				found.setName(changes.name());
			}
			if (changes.email() != null) {
				found.setEmail(changes.email());
			}
			if (changes.ageSpecified()) {
				found.setAge(changes.age());
			}

			validate(found);
			return dao.update(found);
		}));
		LOG.info(() -> "Обновлён пользователь с id=" + id);
		return user;
	}

	@Override
	public void delete(long id) {
		translate(() -> transactions.inTransaction(session -> {
			final UserDao dao = new HibernateUserDao(session);
			final User user = dao.findById(id).orElseThrow(() -> new UserNotFoundException(id));
			dao.delete(user);
			return null;
		}));
		LOG.info(() -> "Удалён пользователь с id=" + id);
	}

	private static <T> T translate(Supplier<T> action) {
		try {
			return action.get();
		} catch (RuntimeException e) {
			throw PersistenceExceptionTranslator.translate(e);
		}
	}

	private static void validate(User user) {
		final Set<ConstraintViolation<User>> violations = VALIDATOR.validate(user);
		if (!violations.isEmpty()) {
			throw new InvalidUserDataException(ValidationErrors.describe(violations));
		}
	}
}
