package io.github.eyebora.metcha.api.greeting;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import io.github.eyebora.metcha.api.support.persistence.JpaAuditingConfig;

/** BaseEntity 감사 컬럼과 논리 삭제를 검증한다. */
@DataJpaTest
@Import({ JpaAuditingConfig.class, GreetingEntityAuditTests.MutableClock.class })
class GreetingEntityAuditTests {

	static final Instant T1 = Instant.parse("2026-01-01T00:00:00Z");

	static final Instant T2 = Instant.parse("2026-01-02T00:00:00Z");

	static Clock clock = Clock.fixed(T1, ZoneOffset.UTC);

	@TestConfiguration(proxyBeanMethods = false)
	static class MutableClock {

		@Bean
		Clock clock() {
			return new Clock() {
				@Override
				public ZoneOffset getZone() {
					return ZoneOffset.UTC;
				}

				@Override
				public Clock withZone(java.time.ZoneId zone) {
					return this;
				}

				@Override
				public Instant instant() {
					return clock.instant();
				}
			};
		}
	}

	@Autowired
	GreetingDao dao;

	@Autowired
	TestEntityManager em;

	@Autowired
	JdbcClient jdbc;

	@Test
	void auditColumnsOnCreateAndDelete() {
		clock = Clock.fixed(T1, ZoneOffset.UTC);
		GreetingEntity entity = dao.saveAndFlush(new GreetingEntity("metcha", "Hello, metcha!"));

		assertThat(entity.getCreatedBy()).isEqualTo(JpaAuditingConfig.SYSTEM_USER);
		assertThat(entity.getCreatedAt()).isEqualTo(T1);
		assertThat(entity.getUpdatedBy()).isEqualTo(JpaAuditingConfig.SYSTEM_USER);
		assertThat(entity.getUpdatedAt()).isEqualTo(T1);
		assertThat(entity.getDeletedAt()).isNull();

		clock = Clock.fixed(T2, ZoneOffset.UTC);
		entity.delete();
		em.flush();
		em.clear();

		Map<String, Object> row = jdbc.sql("select * from greeting where id = ?").param(entity.getId()).query().singleRow();
		assertThat(row.get("deleted_by")).isEqualTo(JpaAuditingConfig.SYSTEM_USER);
		assertThat(row.get("updated_by")).isEqualTo(JpaAuditingConfig.SYSTEM_USER);
		assertThat(jdbc.sql("select count(*) from greeting where created_at = ? and updated_at = ? and deleted_at = ?")
			.params(T1.atOffset(ZoneOffset.UTC), T2.atOffset(ZoneOffset.UTC), T2.atOffset(ZoneOffset.UTC))
			.query(Long.class).single()).isEqualTo(1);

		assertThat(dao.findById(entity.getId())).isEmpty();
		assertThat(dao.count()).isZero();
		assertThat(dao.countByName("metcha")).isZero();
	}
}
