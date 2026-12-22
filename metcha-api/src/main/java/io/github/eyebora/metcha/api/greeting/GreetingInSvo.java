package io.github.eyebora.metcha.api.greeting;

import java.util.Objects;

import io.github.eyebora.metcha.api.support.model.InSvo;

/** 인사 서비스 입력. */
@InSvo
public record GreetingInSvo(String name) {

	public GreetingInSvo {
		Objects.requireNonNull(name, "name");
	}
}
