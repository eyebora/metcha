package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.eyebora.metcha.api.support.version.ApiController;

/** 버전 관리 예제: 같은 경로를 v1, v2가 서로 다른 응답으로 제공한다. */
@ApiController("/greetings")
class GreetingController {

	record GreetingV1(String message) {
	}

	record GreetingV2(String message, String name, Instant at) {
	}

	@GetMapping(version = "1")
	GreetingV1 greetV1(@RequestParam(defaultValue = "world") String name) {
		return new GreetingV1("Hello, " + name + "!");
	}

	@GetMapping(version = "2")
	GreetingV2 greetV2(@RequestParam(defaultValue = "world") String name) {
		return new GreetingV2("Hello, " + name + "!", name, Instant.now());
	}
}
