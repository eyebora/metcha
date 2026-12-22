package io.github.eyebora.metcha.api.support.version;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 버전 관리되는 API 컨트롤러.
 *
 * <p>이 애너테이션이 붙은 컨트롤러는 경로 앞에 {@code /api/v{version}}이 자동으로 붙는다.
 * 각 핸들러 메서드는 {@code @GetMapping(path = "/greetings", version = "1")}처럼 버전을 지정한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestController
@RequestMapping
public @interface ApiController {

	@AliasFor(annotation = RequestMapping.class, attribute = "path")
	String[] value() default {};
}
