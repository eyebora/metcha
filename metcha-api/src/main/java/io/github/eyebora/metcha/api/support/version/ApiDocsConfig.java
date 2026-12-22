package io.github.eyebora.metcha.api.support.version;

import java.lang.reflect.Method;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Swagger UI에서 API 문서를 버전별 그룹으로 나눠 보여준다.
 *
 * <p>그룹은 핸들러의 {@code version} 속성(메서드, 없으면 클래스)으로 나눈다. {@code "1+"}처럼 기준 버전이면
 * 그 버전 이상의 모든 그룹에 들어간다.
 * 지원 버전을 추가하면 여기에도 그룹을 추가한다.
 */
@Configuration(proxyBeanMethods = false)
class ApiDocsConfig {

	@Bean
	GroupedOpenApi v1Api() {
		return versionGroup("1");
	}

	@Bean
	GroupedOpenApi v2Api() {
		return versionGroup("2");
	}

	private static GroupedOpenApi versionGroup(String version) {
		return GroupedOpenApi.builder()
			.group("v" + version)
			.addOpenApiMethodFilter(method -> matches(versionOf(method), version))
			.build();
	}

	private static boolean matches(String declared, String group) {
		if (declared == null || declared.isEmpty()) {
			return false;
		}
		if (declared.endsWith("+")) {
			return Integer.parseInt(group) >= Integer.parseInt(declared.substring(0, declared.length() - 1));
		}
		return declared.equals(group);
	}

	private static String versionOf(Method method) {
		RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
		if (mapping != null && StringUtils.hasText(mapping.version())) {
			return mapping.version();
		}
		mapping = AnnotatedElementUtils.findMergedAnnotation(method.getDeclaringClass(), RequestMapping.class);
		return (mapping != null) ? mapping.version() : null;
	}
}
