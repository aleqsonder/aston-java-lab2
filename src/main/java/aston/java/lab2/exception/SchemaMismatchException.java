package aston.java.lab2.exception;

public final class SchemaMismatchException extends DatabaseException {
	public SchemaMismatchException(String message, Throwable cause) {
		super(message, cause);
	}
}
