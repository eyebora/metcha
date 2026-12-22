package io.github.eyebora.metcha.api.support.persistence;

import java.time.Instant;

import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;

import jakarta.persistence.PreUpdate;

/**
 * {@link BaseEntity#delete()}가 호출된 Entity가 저장될 때 deleted_by, deleted_at을 채운다.
 *
 * <p>Spring Boot는 Hibernate가 Entity 리스너를 Spring 빈으로 만들게 하므로 생성자 주입을 쓸 수 있다.
 */
class SoftDeleteListener {

	private final AuditorAware<String> auditorAware;

	private final DateTimeProvider dateTimeProvider;

	SoftDeleteListener(AuditorAware<String> auditorAware, DateTimeProvider dateTimeProvider) {
		this.auditorAware = auditorAware;
		this.dateTimeProvider = dateTimeProvider;
	}

	@PreUpdate
	void onUpdate(BaseEntity entity) {
		if (entity.isDeleteRequested()) {
			String by = auditorAware.getCurrentAuditor().orElseThrow();
			Instant at = Instant.from(dateTimeProvider.getNow().orElseThrow());
			entity.markDeleted(by, at);
		}
	}
}
