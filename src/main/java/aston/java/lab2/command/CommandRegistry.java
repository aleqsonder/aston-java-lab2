package aston.java.lab2.command;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CommandRegistry {
	private final Map<String, Command> commands = new LinkedHashMap<>();

	public CommandRegistry register(String name, Command command) {
		if (commands.putIfAbsent(name, command) != null) {
			throw new IllegalStateException("команда уже зарегистрирована: " + name);
		}
		return this;
	}

	public Command get(String name) {
		return commands.get(name);
	}

	public Map<String, Command> commands() {
		return Collections.unmodifiableMap(commands);
	}
}
