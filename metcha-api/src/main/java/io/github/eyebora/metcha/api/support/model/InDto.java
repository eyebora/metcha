package io.github.eyebora.metcha.api.support.model;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.github.eyebora.metcha.api.support.meta.FieldMetaValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * 컨트롤러 요청 DTO. 이름은 {리소스}InDto, 특정 버전 전용이면 끝에 V{버전}을 붙인다.
 *
 * <p>record에만 붙인다. 규칙은 ArchitectureTests가 검사한다.
 *
 * <p>Bean Validation 제약이기도 하다. 컨트롤러 파라미터에 {@code @Valid}를 붙이면 각 컴포넌트의
 * {@code @Field} 메타 정보(필수, 길이, 형식, 자릿수)로 검사한다({@link FieldMetaValidator}).
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = FieldMetaValidator.class)
public @interface InDto {

	String message() default "";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
