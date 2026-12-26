package aston.java.lab2.cli;

import aston.java.lab2.command.CommandDispatcher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.logging.Logger;

public final class Repl {
	private static final Logger LOG = Logger.getLogger(Repl.class.getName());
	private static final String PROMPT = "lab2> ";

	private final BufferedReader in;
	private final PrintStream out;
	private final PrintStream err;
	private final CommandDispatcher dispatcher;

	public Repl(BufferedReader in, PrintStream out, PrintStream err, CommandDispatcher dispatcher) {
		this.in = in;
		this.out = out;
		this.err = err;
		this.dispatcher = dispatcher;
	}

	public int run() {
		LOG.info("Вход в REPL");
		while (true) {
			out.print(PROMPT);
			out.flush();

			final String line;
			try {
				line = in.readLine();
			} catch (IOException e) {
				err.println("Ошибка чтения ввода: " + e.getMessage());
				return 1;
			}

			if (line == null) {
				out.println();
				LOG.info("Выход из REPL по концу ввода");
				return 0;
			}

			final List<String> tokens;
			try {
				tokens = CommandLineTokenizer.tokenize(line);
			} catch (IllegalArgumentException e) {
				err.println("Ошибка: " + e.getMessage());
				continue;
			}

			if (tokens.isEmpty()) {
				continue;
			}

			final String name = tokens.get(0);
			if (name.equalsIgnoreCase("exit") || name.equalsIgnoreCase("quit")) {
				if (tokens.size() > 1) {
					err.println("Ошибка: команда " + name + " не принимает аргументов.");
					continue;
				}
				LOG.info("Выход из REPL");
				return 0;
			}

			dispatcher.dispatch(tokens.toArray(String[]::new));
		}
	}
}
