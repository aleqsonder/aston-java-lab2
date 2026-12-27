package aston.java.lab2.exception;

public final class DataAccessException extends DatabaseException {
	public DataAccessException(Throwable cause) {
		super("не удалось выполнить операцию с базой данных", cause);
	}

	public DataAccessException(String message, Throwable cause) {
		super(message, cause);
	}
}
