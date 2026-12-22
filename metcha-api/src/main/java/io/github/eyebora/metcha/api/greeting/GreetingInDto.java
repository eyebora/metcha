package io.github.eyebora.metcha.api.greeting;

import io.github.eyebora.metcha.api.support.model.InDto;
import jakarta.validation.constraints.Size;

/** 인사 요청. v1, v2가 함께 쓴다. */
@InDto
public record GreetingInDto(
		@Size(max = 50) String name) {

	public GreetingInDto {
		if (name == null || name.isBlank()) {
			name = "world";
		}
	}

	GreetingInSvo toSvo() {
		return new GreetingInSvo(name);
	}
}
