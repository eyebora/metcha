package io.github.eyebora.metcha.api.greeting;

import org.springframework.web.bind.annotation.GetMapping;

import io.github.eyebora.metcha.api.support.version.ApiController;
import jakarta.validation.Valid;

/** 버전 관리 예제: v1, v2가 같은 서비스를 호출하고 응답 형태만 다르게 만든다. */
@ApiController("/greetings")
class GreetingController {

	private final GreetingService greetingService;

	GreetingController(GreetingService greetingService) {
		this.greetingService = greetingService;
	}

	@GetMapping(version = "1")
	GreetingOutDtoV1 greetV1(@Valid GreetingInDto in) {
		return GreetingOutDtoV1.from(greetingService.greet(in.toSvo()));
	}

	@GetMapping(version = "2")
	GreetingOutDtoV2 greetV2(@Valid GreetingInDto in) {
		return GreetingOutDtoV2.from(greetingService.greet(in.toSvo()));
	}
}
