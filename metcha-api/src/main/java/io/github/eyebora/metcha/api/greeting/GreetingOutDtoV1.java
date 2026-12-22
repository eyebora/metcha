package io.github.eyebora.metcha.api.greeting;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.model.OutDto;
import io.github.eyebora.metcha.api.term.Term;

/** 인사 응답 (v1). */
@OutDto
public record GreetingOutDtoV1(
		@Field(Term.GREETING_MESSAGE) String message) {

	static GreetingOutDtoV1 from(GreetingOutSvo out) {
		return new GreetingOutDtoV1(out.message());
	}
}
