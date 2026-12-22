package io.github.eyebora.metcha.api.greeting;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GreetingServiceImpl implements GreetingService {

	private final GreetingDao greetingDao;

	private final Clock clock;

	GreetingServiceImpl(GreetingDao greetingDao, Clock clock) {
		this.greetingDao = greetingDao;
		this.clock = clock;
	}

	@Override
	@Transactional
	public GreetingOutSvo greet(GreetingInSvo in) {
		GreetingEntity saved = greetingDao.save(
				new GreetingEntity(in.name(), "Hello, " + in.name() + "!", Instant.now(clock)));
		long count = greetingDao.countByName(in.name());
		return toOutSvo(saved, count);
	}

	private static GreetingOutSvo toOutSvo(GreetingEntity entity, long count) {
		return new GreetingOutSvo(entity.getMessage(), entity.getName(), count, entity.getGreetedAt());
	}
}
