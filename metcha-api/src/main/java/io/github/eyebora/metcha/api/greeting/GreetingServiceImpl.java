package io.github.eyebora.metcha.api.greeting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GreetingServiceImpl implements GreetingService {

	private final GreetingDao greetingDao;

	GreetingServiceImpl(GreetingDao greetingDao) {
		this.greetingDao = greetingDao;
	}

	@Override
	@Transactional
	public GreetingOutSvo greet(GreetingInSvo in) {
		GreetingEntity saved = greetingDao.save(new GreetingEntity(in.name(), "Hello, " + in.name() + "!"));
		long count = greetingDao.countByName(in.name());
		return toOutSvo(saved, count);
	}

	private static GreetingOutSvo toOutSvo(GreetingEntity entity, long count) {
		return new GreetingOutSvo(entity.getMessage(), entity.getName(), count, entity.getCreatedAt());
	}
}
