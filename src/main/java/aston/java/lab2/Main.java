package aston.java.lab2;

import aston.java.lab2.config.LoggingConfig;

public final class Main {
	private Main() {
	}

	public static void main(String[] args) {
		LoggingConfig.configure();
		final Application application = new Application(System.getenv(), System.in, System.out, System.err);
		System.exit(application.run(args));
	}
}
