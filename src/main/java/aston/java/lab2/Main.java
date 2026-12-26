package aston.java.lab2;

public final class Main {
	private Main() {
	}

	public static void main(String[] args) {
		final Application application = new Application(System.getenv(), System.in, System.out, System.err);
		System.exit(application.run(args));
	}
}
