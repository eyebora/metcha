package io.github.eyebora.metcha.api.greeting;

import java.util.Objects;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.meta.Masker;
import io.github.eyebora.metcha.api.support.model.InSvo;
import io.github.eyebora.metcha.api.term.Term;

/** 인사 서비스 입력. */
@InSvo
public record GreetingInSvo(
		@Field(value = Term.PERSON_NAME, required = true) String name) {

	public GreetingInSvo {
		Objects.requireNonNull(name, "name");
	}

	@Override
	public String toString() {
		return Masker.toString(this);
	}
}
