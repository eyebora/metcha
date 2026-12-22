package io.github.eyebora.metcha.api.greeting;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/** 인사 기록 DAO. 구현은 Spring Data JPA가 만든다. */
public interface GreetingDao extends JpaRepository<GreetingEntity, UUID> {

	long countByName(String name);
}
