package io.github.eyebora.metcha.api.greeting;

import java.util.Objects;

import org.hibernate.annotations.SQLRestriction;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.persistence.BaseEntity;
import io.github.eyebora.metcha.api.term.Term;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** 인사 기록. 인사한 시각은 created_at이다. */
@Entity
@Table(name = "greeting")
@SQLRestriction(BaseEntity.NOT_DELETED)
public class GreetingEntity extends BaseEntity {

	@Field(value = Term.PERSON_NAME, required = true)
	private String name;

	@Field(value = Term.GREETING_MESSAGE, required = true)
	private String message;

	/** JPA 전용. */
	protected GreetingEntity() {
	}

	public GreetingEntity(String name, String message) {
		this.name = Objects.requireNonNull(name, "name");
		this.message = Objects.requireNonNull(message, "message");
	}

	public String getName() {
		return name;
	}

	public String getMessage() {
		return message;
	}
}
