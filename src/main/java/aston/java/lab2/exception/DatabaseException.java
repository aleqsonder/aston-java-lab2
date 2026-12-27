package aston.java.lab2.exception;

public abstract class DatabaseException extends ApplicationException {
	protected DatabaseException(String message) {
		super(message);
	}

	protected DatabaseException(String message, Throwable cause) {
		super(message, cause);
	}
}
