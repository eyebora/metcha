package io.github.eyebora.metcha.api.greeting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import io.github.eyebora.metcha.api.support.persistence.JpaAuditingConfig;

/** ServiceImpl + DAO를 H2(Flyway 스키마)로 함께 검증한다. */
@DataJpaTest
@Import({ GreetingServiceImpl.class, JpaAuditingConfig.class, GreetingServiceImplTests.FixedClock.class })
class GreetingServiceImplTests {

	static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

	@TestConfiguration(proxyBeanMethods = false)
	static class FixedClock {

		@Bean
		Clock clock() {
			return Clock.fixed(NOW, ZoneOffset.UTC);
		}
	}

	@Autowired
	GreetingService service;

	@Autowired
	GreetingDao dao;

	@Test
	void greetSavesHistoryAndCounts() {
		GreetingOutSvo first = service.greet(new GreetingInSvo("metcha"));
		GreetingOutSvo second = service.greet(new GreetingInSvo("metcha"));
		service.greet(new GreetingInSvo("other"));

		assertThat(first).isEqualTo(new GreetingOutSvo("Hello, metcha!", "metcha", 1, NOW));
		assertThat(second.count()).isEqualTo(2);
		assertThat(dao.count()).isEqualTo(3);
	}

	@Test
	void idIsUuidV7() {
		service.greet(new GreetingInSvo("metcha"));

		assertThat(dao.findAll()).singleElement()
			.satisfies(e -> assertThat(e.getId().version()).isEqualTo(7));
	}

	@Test
	void inSvoRequiresName() {
		assertThatNullPointerException().isThrownBy(() -> new GreetingInSvo(null));
	}
}
