package io.github.eyebora.metcha.api.support.model;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Service 결과 객체. 이름은 {리소스}OutSvo. API 버전과 무관하며 웹 계층(Dto)에 의존하지 않는다.
 *
 * <p>record에만 붙인다. 규칙은 ArchitectureTests가 검사한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OutSvo {
}
