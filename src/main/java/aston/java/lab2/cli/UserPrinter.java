package aston.java.lab2.cli;

import aston.java.lab2.model.User;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class UserPrinter {
	private UserPrinter() {
	}

	public static void printUsers(List<User> users, PrintStream out) {
		if (users.isEmpty()) {
			out.println("Пользователи не найдены.");
			return;
		}

		int idWidth = "ID".length();
		int nameWidth = "NAME".length();
		int emailWidth = "EMAIL".length();
		int ageWidth = "AGE".length();

		for (User user : users) {
			idWidth = Math.max(idWidth, String.valueOf(user.getId()).length());
			nameWidth = Math.max(nameWidth, String.valueOf(user.getName()).length());
			emailWidth = Math.max(emailWidth, String.valueOf(user.getEmail()).length());
			ageWidth = Math.max(ageWidth, ageText(user).length());
		}

		out.printf("%-" + idWidth + "s  %-" + nameWidth + "s  %-" + emailWidth + "s  %-" + ageWidth + "s  %s%n",
			"ID", "NAME", "EMAIL", "AGE", "CREATED_AT");
		for (User user : users) {
			out.printf("%-" + idWidth + "s  %-" + nameWidth + "s  %-" + emailWidth + "s  %-" + ageWidth + "s  %s%n",
				user.getId(),
				user.getName(),
				user.getEmail(),
				ageText(user),
				createdAtText(user));
		}
	}

	private static String ageText(User user) {
		return user.getAge() == null ? "-" : user.getAge().toString();
	}

	private static String createdAtText(User user) {
		return user.getCreatedAt() == null
			? "-"
			: user.getCreatedAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
	}
}
