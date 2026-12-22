package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.meta.Masker;
import io.github.eyebora.metcha.api.support.model.OutDto;
import io.github.eyebora.metcha.api.term.Term;

/** 인사 응답 (v2). v1에 이름, 지금까지 인사받은 횟수, 응답 시각을 더했다. */
@OutDto
public record GreetingOutDtoV2(
		@Field(Term.GREETING_MESSAGE) String message,
		@Field(Term.PERSON_NAME) String name,
		@Field(Term.GREETING_COUNT) long count,
		@Field(Term.GREETED_AT) Instant at) {

	static GreetingOutDtoV2 from(GreetingOutSvo out) {
		return new GreetingOutDtoV2(out.message(), out.name(), out.count(), out.at());
	}

	@Override
	public String toString() {
		return Masker.toString(this);
	}
}
