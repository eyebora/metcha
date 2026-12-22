package io.github.eyebora.metcha.api.greeting;

import io.github.eyebora.metcha.api.support.model.OutDto;

/** 인사 응답 (v1). */
@OutDto
public record GreetingOutDtoV1(String message) {

	static GreetingOutDtoV1 from(GreetingOutSvo out) {
		return new GreetingOutDtoV1(out.message());
	}
}
