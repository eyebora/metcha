package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;

import io.github.eyebora.metcha.api.support.model.OutDto;

/** 인사 응답 (v2). v1에 이름과 응답 시각을 더했다. */
@OutDto
public record GreetingOutDtoV2(String message, String name, Instant at) {

	static GreetingOutDtoV2 from(GreetingOutSvo out) {
		return new GreetingOutDtoV2(out.message(), out.name(), out.at());
	}
}
