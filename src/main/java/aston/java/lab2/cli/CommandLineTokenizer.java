package aston.java.lab2.cli;

import java.util.ArrayList;
import java.util.List;

public final class CommandLineTokenizer {
	private CommandLineTokenizer() {
	}

	public static List<String> tokenize(String line) {
		final List<String> tokens = new ArrayList<>();
		final StringBuilder token = new StringBuilder();
		boolean inToken = false;
		char quote = 0;

		for (int i = 0; i < line.length(); i++) {
			final char c = line.charAt(i);

			if (quote != 0) {
				if (c == quote) {
					quote = 0;
				} else if (c == '\\' && quote == '"') {
					if (i + 1 >= line.length()) {
						throw new IllegalArgumentException("незавершенное экранирование");
					}
					token.append(line.charAt(++i));
				} else {
					token.append(c);
				}
				continue;
			}

			if (Character.isWhitespace(c)) {
				if (inToken) {
					tokens.add(token.toString());
					token.setLength(0);
					inToken = false;
				}
				continue;
			}

			if (c == '\'' || c == '"') {
				quote = c;
				inToken = true;
			} else if (c == '\\') {
				if (i + 1 >= line.length()) {
					throw new IllegalArgumentException("незавершенное экранирование");
				}
				token.append(line.charAt(++i));
				inToken = true;
			} else {
				token.append(c);
				inToken = true;
			}
		}

		if (quote != 0) {
			throw new IllegalArgumentException("незакрытая кавычка");
		}
		if (inToken) {
			tokens.add(token.toString());
		}
		return tokens;
	}
}
