package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 인사 기록. */
@Entity
@Table(name = "greeting")
public class GreetingEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 50)
	private String name;

	@Column(nullable = false, length = 100)
	private String message;

	@Column(nullable = false)
	private Instant greetedAt;

	/** JPA 전용. */
	protected GreetingEntity() {
	}

	public GreetingEntity(String name, String message, Instant greetedAt) {
		this.name = Objects.requireNonNull(name, "name");
		this.message = Objects.requireNonNull(message, "message");
		this.greetedAt = Objects.requireNonNull(greetedAt, "greetedAt");
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getMessage() {
		return message;
	}

	public Instant getGreetedAt() {
		return greetedAt;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof GreetingEntity other && id != null && id.equals(other.id));
	}

	@Override
	public int hashCode() {
		return GreetingEntity.class.hashCode();
	}
}
