package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.meta.Masker;
import io.github.eyebora.metcha.api.support.model.OutSvo;
import io.github.eyebora.metcha.api.term.Term;

/** 인사 서비스 결과. 버전별 응답(OutDto)은 여기서 필요한 값만 골라 만든다. */
@OutSvo
public record GreetingOutSvo(
		@Field(Term.GREETING_MESSAGE) String message,
		@Field(Term.PERSON_NAME) String name,
		@Field(Term.GREETING_COUNT) long count,
		@Field(Term.GREETED_AT) Instant at) {

	@Override
	public String toString() {
		return Masker.toString(this);
	}
}
