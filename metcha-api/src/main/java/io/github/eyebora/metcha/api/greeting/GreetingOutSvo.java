package io.github.eyebora.metcha.api.greeting;

import java.time.Instant;

import io.github.eyebora.metcha.api.support.model.OutSvo;

/** 인사 서비스 결과. 버전별 응답(OutDto)은 여기서 필요한 값만 골라 만든다. */
@OutSvo
public record GreetingOutSvo(String message, String name, long count, Instant at) {
}
