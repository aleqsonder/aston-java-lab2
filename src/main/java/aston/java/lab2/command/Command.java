package aston.java.lab2.command;

public interface Command {
	void execute(String... args);

	String help();
}
