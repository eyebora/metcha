package io.github.eyebora.metcha.api.greeting;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.meta.Masker;
import io.github.eyebora.metcha.api.support.model.InDto;
import io.github.eyebora.metcha.api.term.Term;

/** 인사 요청. v1, v2가 함께 쓴다. 이름을 비우면 world. */
@InDto
public record GreetingInDto(
		@Field(Term.PERSON_NAME) String name) {

	public GreetingInDto {
		if (name == null || name.isBlank()) {
			name = "world";
		}
	}

	GreetingInSvo toSvo() {
		return new GreetingInSvo(name);
	}

	@Override
	public String toString() {
		return Masker.toString(this);
	}
}
