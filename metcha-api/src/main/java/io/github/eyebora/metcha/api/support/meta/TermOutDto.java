package io.github.eyebora.metcha.api.support.meta;

import io.github.eyebora.metcha.api.term.Term;
import io.github.eyebora.metcha.api.support.model.OutDto;

/** 메타 API: 표준 용어 하나. 암호화 여부는 내부 정보라 내보내지 않는다. */
@OutDto
public record TermOutDto(String term, String label, String type, int length, int precision, int scale, String format,
		String pattern, String codeGroup, String mask, String description, String example) {

	static TermOutDto from(Term term) {
		TermSpec s = term.spec();
		return new TermOutDto(term.name(), s.name(), s.type().name(), s.length(), s.precision(), s.scale(), s.format(),
				s.pattern(), s.codeGroup(), s.mask().name(), s.description(), s.example());
	}
}
