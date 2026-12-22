package io.github.eyebora.metcha.api.support.version;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * {@link ApiController} 컨트롤러에 {@code /api/v{version}} 접두사를 붙인다.
 *
 * <p>버전 해석(경로의 두 번째 세그먼트, 지원 버전 목록)은 application.yaml의
 * {@code spring.mvc.apiversion.*} 설정이 맡는다.
 */
@Configuration(proxyBeanMethods = false)
class ApiVersionConfig implements WebMvcConfigurer {

	static final String API_PREFIX = "/api/v{version}";

	@Override
	public void configurePathMatch(PathMatchConfigurer configurer) {
		configurer.addPathPrefix(API_PREFIX, HandlerTypePredicate.forAnnotation(ApiController.class));
	}
}
