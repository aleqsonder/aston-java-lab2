package aston.java.lab2.exception;

public abstract class DomainException extends ApplicationException {
	protected DomainException(String message) {
		super(message);
	}

	protected DomainException(String message, Throwable cause) {
		super(message, cause);
	}
}
