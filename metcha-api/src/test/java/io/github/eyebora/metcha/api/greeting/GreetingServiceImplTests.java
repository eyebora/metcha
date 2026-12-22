package io.github.eyebora.metcha.api.greeting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class GreetingServiceImplTests {

	static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

	GreetingService service = new GreetingServiceImpl(Clock.fixed(NOW, ZoneOffset.UTC));

	@Test
	void greet() {
		GreetingOutSvo out = service.greet(new GreetingInSvo("metcha"));

		assertThat(out).isEqualTo(new GreetingOutSvo("Hello, metcha!", "metcha", NOW));
	}

	@Test
	void inSvoRequiresName() {
		assertThatNullPointerException().isThrownBy(() -> new GreetingInSvo(null));
	}
}
