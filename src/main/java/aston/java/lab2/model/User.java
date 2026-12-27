package aston.java.lab2.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "имя обязательно")
	@Column(nullable = false)
	private String name;

	@NotBlank(message = "email обязателен")
	@Email(message = "некорректный email")
	@Size(max = 128, message = "email длиннее 128 символов")
	@Column(nullable = false, unique = true, length = 128)
	private String email;

	@Min(value = 0, message = "возраст не может быть отрицательным")
	@Column
	private Integer age;

	@Column(
		name = "created_at",
		nullable = false,
		insertable = false,
		updatable = false)
	private OffsetDateTime createdAt;

	protected User() {}

	public User(String name, String email, Integer age) {
		this.name = name;
		this.email = email;
		this.age = age;
	}

	public Long getId() { return id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public Integer getAge() { return age; }
	public void setAge(Integer age) { this.age = age; }

	public OffsetDateTime getCreatedAt() { return createdAt; }

	@Override
	public String toString() {
		return "User{" +
			"id=" + id +
			", name='" + name + '\'' +
			", email='" + email + '\'' +
			", age=" + age +
			", createdAt=" + createdAt +
			'}';
	}
}
