package io.github.eyebora.metcha.api.support.meta;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.github.eyebora.metcha.api.term.Term;

/**
 * DTO·SVO record 컴포넌트의 메타 정보. 한글명, 길이 등은 참조한 {@link Term}에서 온다.
 *
 * <pre>
 * &#64;InDto
 * public record CustomerInDto(&#64;Field(value = Term.PERSON_NAME, required = true) String name) { }
 * </pre>
 */
@Target({ ElementType.RECORD_COMPONENT, ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Field {

	/** 표준 용어. */
	Term value();

	/** 필수 여부. InDto에서 검사한다. */
	boolean required() default false;

	/** 이 필드가 생긴 API 버전(예: "2"). 문서와 메타 API에만 쓴다. */
	String since() default "";
}
