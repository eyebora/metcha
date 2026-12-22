package io.github.eyebora.metcha.api.support.meta;

import java.util.List;

import io.github.eyebora.metcha.api.support.model.OutDto;

/** 메타 API: DTO 하나와 그 필드들. */
@OutDto
public record ModelOutDto(String name, String kind, String charset, List<FieldOutDto> fields) {

	public ModelOutDto {
		fields = List.copyOf(fields);
	}

	static ModelOutDto from(MetaRegistry.Model model, MetaCharset charset) {
		return new ModelOutDto(model.name(), model.kind().name(), charset.displayName(),
				model.fields().stream().map(FieldOutDto::from).toList());
	}
}
