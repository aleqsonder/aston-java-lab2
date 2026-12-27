package aston.java.lab2.exception;

public final class DuplicateEmailException extends DomainException {
	public DuplicateEmailException(Throwable cause) {
		super("пользователь с таким email уже существует", cause);
	}
}
