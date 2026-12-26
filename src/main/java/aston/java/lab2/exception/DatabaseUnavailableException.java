package aston.java.lab2.exception;

public final class DatabaseUnavailableException extends DatabaseException {
	public DatabaseUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}
}
