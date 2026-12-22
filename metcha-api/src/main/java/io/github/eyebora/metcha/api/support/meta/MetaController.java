package io.github.eyebora.metcha.api.support.meta;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import io.github.eyebora.metcha.api.support.version.ApiController;
import io.github.eyebora.metcha.api.term.Term;

/**
 * 메타 정보 조회 API. 웹 화면이 라벨, 필수 여부, 입력 길이 제한을 서버 메타 정보에서 가져가도록 한다.
 *
 * <p>공개 대상은 DTO(InDto, OutDto)와 표준 용어뿐이다. SVO는 내부 모델이라 내보내지 않는다.
 * 모든 API 버전에서 같은 응답을 준다(version = "1+").
 */
@ApiController("/meta")
class MetaController {

	private final MetaRegistry registry;

	private final MetaCharset charset;

	MetaController(MetaRegistry registry, MetaProperties properties) {
		this.registry = registry;
		this.charset = properties.charset();
	}

	@GetMapping(path = "/terms", version = "1+")
	List<TermOutDto> terms() {
		return Arrays.stream(Term.values()).map(TermOutDto::from).toList();
	}

	@GetMapping(path = "/models", version = "1+")
	List<ModelOutDto> models() {
		return registry.models().stream()
			.filter(m -> m.kind().isDto() && !m.isFramework())
			.map(m -> ModelOutDto.from(m, charset))
			.toList();
	}

	@GetMapping(path = "/models/{name}", version = "1+")
	ModelOutDto model(@PathVariable String name) {
		return registry.find(name)
			.filter(m -> m.kind().isDto() && !m.isFramework())
			.map(m -> ModelOutDto.from(m, charset))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모델이 없습니다: " + name));
	}
}
