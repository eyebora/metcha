package io.github.eyebora.metcha.api.greeting;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;

@Service
class GreetingServiceImpl implements GreetingService {

	private final Clock clock;

	GreetingServiceImpl(Clock clock) {
		this.clock = clock;
	}

	@Override
	public GreetingOutSvo greet(GreetingInSvo in) {
		return new GreetingOutSvo("Hello, " + in.name() + "!", in.name(), Instant.now(clock));
	}
}
