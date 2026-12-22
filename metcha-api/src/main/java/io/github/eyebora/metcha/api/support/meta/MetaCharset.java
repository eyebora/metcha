package io.github.eyebora.metcha.api.support.meta;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 길이(바이트)를 셀 때 쓰는 인코딩. {@code metcha.meta.charset}으로 정한다.
 *
 * <p>한글 한 글자는 UTF-8에서 3바이트, MS949와 EUC-KR에서 2바이트다. 예: 길이 6이면 UTF-8은 한글 2자,
 * MS949·EUC-KR은 3자까지 들어간다. EUC-KR은 완성형 한글 2,350자만 표현하므로 '똠' 같은 글자는 쓸 수 없다.
 */
public enum MetaCharset {

	UTF_8(StandardCharsets.UTF_8),
	MS949(Charset.forName("MS949")),
	EUC_KR(Charset.forName("EUC-KR"));

	private final Charset charset;

	MetaCharset(Charset charset) {
		this.charset = charset;
	}

	public Charset charset() {
		return charset;
	}

	/** 표시용 이름. 예: UTF-8, MS949, EUC-KR */
	public String displayName() {
		return name().replace('_', '-');
	}

	public boolean canEncode(String s) {
		return charset.newEncoder().canEncode(s);
	}

	public int byteLength(String s) {
		return s.getBytes(charset).length;
	}
}
