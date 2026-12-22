package io.github.eyebora.metcha.api.support.model;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러 응답 DTO. 이름은 {리소스}OutDto, 특정 버전 전용이면 끝에 V{버전}을 붙인다.
 *
 * <p>record에만 붙인다. 규칙은 ArchitectureTests가 검사한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OutDto {
}
