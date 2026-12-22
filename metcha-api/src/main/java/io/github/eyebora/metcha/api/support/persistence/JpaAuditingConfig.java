package io.github.eyebora.metcha.api.support.persistence;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 감사 컬럼(등록·변경·삭제)의 사용자 id와 시각을 정한다.
 *
 * <p>아직 인증이 없어서 사용자 id는 항상 {@value #SYSTEM_USER}다. 인증을 붙이면 {@link #auditorAware()}만 바꾼다.
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing(auditorAwareRef = "auditorAware", dateTimeProviderRef = "auditingDateTimeProvider")
public class JpaAuditingConfig {

	public static final String SYSTEM_USER = "system";

	@Bean
	AuditorAware<String> auditorAware() {
		return () -> Optional.of(SYSTEM_USER);
	}

	@Bean
	DateTimeProvider auditingDateTimeProvider(Clock clock) {
		return () -> Optional.of(Instant.now(clock));
	}
}
