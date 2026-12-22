package io.github.eyebora.metcha.api.support.meta;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 메타 정보 설정.
 *
 * @param charset 길이(바이트)를 셀 인코딩. UTF-8(기본), MS949, EUC-KR
 */
@ConfigurationProperties("metcha.meta")
public record MetaProperties(MetaCharset charset) {

	public MetaProperties {
		if (charset == null) {
			charset = MetaCharset.UTF_8;
		}
	}
}
