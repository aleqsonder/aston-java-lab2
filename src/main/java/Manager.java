import org.hibernate.cfg.Configuration;

public class Manager {
	public static void main(String[] args) {
		final var sessionFactory = new Configuration()
			.addAnnotatedClass(User.class)
			.buildSessionFactory();

		try (final var session = sessionFactory.openSession()) {
			session.createQuery("from User order by id", User.class)
				.getResultStream().forEach(System.out::println);
		}
	}
}
