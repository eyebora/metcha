package io.github.eyebora.metcha.api.support.meta;

import io.github.eyebora.metcha.api.support.model.OutDto;

/** 메타 API: 필드 하나. 웹 화면의 라벨과 입력 제한에 쓴다. 길이는 바이트이며 인코딩은 ModelOutDto.charset. */
@OutDto
public record FieldOutDto(String field, String term, String label, String type, int length, int precision, int scale,
		String format, String pattern, boolean required, String since, String codeGroup, String mask,
		String description, String example) {

	static FieldOutDto from(FieldMeta meta) {
		TermSpec s = meta.spec();
		return new FieldOutDto(meta.field(), meta.term().name(), s.name(), s.type().name(), s.length(), s.precision(),
				s.scale(), s.format(), s.pattern(), meta.required(), meta.since(), s.codeGroup(), s.mask().name(),
				s.description(), s.example());
	}
}
