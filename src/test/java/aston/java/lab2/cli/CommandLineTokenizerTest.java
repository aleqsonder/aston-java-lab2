package aston.java.lab2.cli;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandLineTokenizerTest {
	@Test
	void splitsPlainArgumentsByWhitespace() {
		assertEquals(List.of("create", "Ivan", "ivan@example.com", "25"),
			CommandLineTokenizer.tokenize("  create   Ivan ivan@example.com\t25  "));
	}

	@Test
	void supportsQuotedArgumentsWithSpaces() {
		assertEquals(List.of("create", "Ivan Petrov", "ivan@example.com"),
			CommandLineTokenizer.tokenize("create \"Ivan Petrov\" ivan@example.com"));
		assertEquals(List.of("create", "Ivan Petrov", "ivan@example.com"),
			CommandLineTokenizer.tokenize("create 'Ivan Petrov' ivan@example.com"));
	}

	@Test
	void supportsEmptyQuotedArgument() {
		assertEquals(List.of("create", "Ivan", ""),
			CommandLineTokenizer.tokenize("create Ivan \"\""));
	}

	@Test
	void supportsEscapedCharacters() {
		assertEquals(List.of("create", "Ivan \"Petrov\"", "a b"),
			CommandLineTokenizer.tokenize("create \"Ivan \\\"Petrov\\\"\" a\\ b"));
	}

	@Test
	void returnsEmptyListForBlankLine() {
		assertEquals(List.of(), CommandLineTokenizer.tokenize("   "));
	}

	@Test
	void rejectsUnclosedQuote() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
			() -> CommandLineTokenizer.tokenize("create \"Ivan Petrov"));
		assertEquals("незакрытая кавычка", exception.getMessage());
	}

	@Test
	void rejectsTrailingEscape() {
		assertThrows(IllegalArgumentException.class,
			() -> CommandLineTokenizer.tokenize("create Ivan\\"));
	}
}
