package aston.java.lab2.exception;

public final class UserNotFoundException extends DomainException {
	public UserNotFoundException(long id) {
		super("пользователь с id=" + id + " не найден");
	}
}
