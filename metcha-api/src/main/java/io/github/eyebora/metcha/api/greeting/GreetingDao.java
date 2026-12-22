package io.github.eyebora.metcha.api.greeting;

import org.springframework.data.jpa.repository.JpaRepository;

/** 인사 기록 DAO. 구현은 Spring Data JPA가 만든다. */
public interface GreetingDao extends JpaRepository<GreetingEntity, Long> {

	long countByName(String name);
}
