package io.github.eyebora.metcha.api.support.meta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.method.HandlerMethod;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;

/** Swagger 문서에 {@link Field} 메타 정보(한글명, 설명, 길이, 필수, 형식, 예시)를 넣는다. */
@Component
class MetaOpenApiCustomizer implements GlobalOpenApiCustomizer, GlobalOperationCustomizer {

	private final MetaRegistry registry;

	private final MetaCharset charset;

	MetaOpenApiCustomizer(MetaRegistry registry, MetaProperties properties) {
		this.registry = registry;
		this.charset = properties.charset();
	}

	/** 요청 본문과 응답 스키마. */
	@Override
	@SuppressWarnings("rawtypes")
	public void customise(OpenAPI openApi) {
		if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
			return;
		}
		for (Map.Entry<String, Schema> entry : openApi.getComponents().getSchemas().entrySet()) {
			Schema<?> schema = entry.getValue();
			registry.find(entry.getKey()).ifPresent(model -> {
				Map<String, Schema> properties = schema.getProperties();
				for (FieldMeta meta : model.fields()) {
					Schema<?> property = (properties != null) ? properties.get(meta.field()) : null;
					if (property != null) {
						apply(property, meta);
					}
					if (meta.required() && (schema.getRequired() == null || !schema.getRequired().contains(meta.field()))) {
						schema.addRequiredItem(meta.field());
					}
				}
			});
		}
	}

	/** GET 요청처럼 InDto가 쿼리 파라미터로 펼쳐진 경우. */
	@Override
	public Operation customize(Operation operation, HandlerMethod handlerMethod) {
		if (operation.getParameters() == null) {
			return operation;
		}
		for (MethodParameter parameter : handlerMethod.getMethodParameters()) {
			if (parameter.hasParameterAnnotation(RequestBody.class)) {
				continue;
			}
			registry.find(parameter.getParameterType()).ifPresent(model -> {
				for (FieldMeta meta : model.fields()) {
					for (Parameter p : operation.getParameters()) {
						if (meta.field().equals(p.getName())) {
							p.setDescription(describe(meta));
							p.setRequired(meta.required());
							if (!meta.spec().example().isEmpty()) {
								p.setExample(meta.spec().example());
							}
							if (p.getSchema() != null) {
								apply(p.getSchema(), meta);
							}
						}
					}
				}
			});
		}
		return operation;
	}

	private void apply(Schema<?> schema, FieldMeta meta) {
		TermSpec spec = meta.spec();
		schema.setTitle(spec.name());
		schema.setDescription(describe(meta));
		if (spec.length() > 0) {
			// JSON Schema의 maxLength는 문자 수다. 바이트 제한은 설명에 적고, 여기에는 상한만 둔다.
			schema.setMaxLength(spec.length());
		}
		if (!spec.pattern().isEmpty()) {
			schema.setPattern(spec.pattern());
		}
		if (!spec.example().isEmpty()) {
			schema.setExample(spec.example());
		}
	}

	String describe(FieldMeta meta) {
		TermSpec spec = meta.spec();
		List<String> parts = new ArrayList<>();
		parts.add(spec.name());
		if (!spec.description().isEmpty()) {
			parts.add(spec.description());
		}
		if (spec.length() > 0) {
			parts.add("최대 " + spec.length() + "바이트(" + charset.displayName() + ")");
		}
		if (spec.type() == TermType.NUMBER) {
			parts.add("정수 " + (spec.precision() - spec.scale()) + "자리"
					+ (spec.scale() > 0 ? ", 소수 " + spec.scale() + "자리" : ""));
		}
		if (!spec.format().isEmpty()) {
			parts.add("형식 " + spec.format());
		}
		if (!spec.codeGroup().isEmpty()) {
			parts.add("공통코드 " + spec.codeGroup());
		}
		if (!meta.since().isEmpty()) {
			parts.add("v" + meta.since() + "부터");
		}
		return String.join(". ", parts);
	}
}
