package io.github.eyebora.metcha.api.support.meta;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import io.github.eyebora.metcha.api.term.Term;

/**
 * record 컴포넌트 하나의 메타 정보.
 *
 * @param field Java 필드 이름(JSON 이름과 같다)
 * @param term 표준 용어
 * @param required 필수 여부
 * @param since 도입 API 버전
 * @param component record 컴포넌트
 */
public record FieldMeta(String field, Term term, boolean required, String since, RecordComponent component) {

	private static final ClassValue<List<FieldMeta>> CACHE = new ClassValue<>() {
		@Override
		protected List<FieldMeta> computeValue(Class<?> type) {
			if (!type.isRecord()) {
				return List.of();
			}
			return Arrays.stream(type.getRecordComponents())
				.map(c -> {
					Field f = c.getAnnotation(Field.class);
					return (f != null) ? new FieldMeta(c.getName(), f.value(), f.required(), f.since(), c) : null;
				})
				.filter(Objects::nonNull)
				.toList();
		}
	};

	/** record 타입의 {@link Field}가 붙은 컴포넌트 메타 정보. 선언 순서대로 돌려준다. */
	public static List<FieldMeta> of(Class<?> type) {
		return CACHE.get(type);
	}

	public TermSpec spec() {
		return term.spec();
	}

	public String label() {
		return term.spec().name();
	}

	Object valueOf(Object record) {
		try {
			return component.getAccessor().invoke(record);
		}
		catch (ReflectiveOperationException ex) {
			throw new IllegalStateException("Cannot read " + field + " of " + record.getClass().getName(), ex);
		}
	}
}
