package io.github.eyebora.metcha.api.support.meta;

/**
 * 표준 용어 하나의 메타 정보. {@code Term} enum에서 정적 팩토리와 with 메서드로 만든다.
 *
 * <pre>
 * PHONE_NUMBER(TermSpec.text("전화번호", 13).pattern("^\\d{2,3}-\\d{3,4}-\\d{4}$").mask(MaskType.PHONE))
 * </pre>
 *
 * @param name 한글명
 * @param type 값 종류
 * @param length 최대 길이(바이트). {@code metcha.meta.charset} 인코딩으로 센다. TEXT, CODE, 문자열 DATE에 쓴다.
 * 0이면 검사하지 않는다.
 * @param precision 숫자 전체 자릿수(NUMBER)
 * @param scale 숫자 소수 자릿수(NUMBER)
 * @param format 날짜 형식(예: yyyyMMdd). 문자열 날짜 값을 검사한다.
 * @param pattern 값이 맞아야 하는 정규식
 * @param mask 마스킹 유형
 * @param codeGroup 공통코드 그룹. 공통코드 기능이 생기면 값을 검사한다.
 * @param encrypted DB에 암호화해 저장해야 하는 값인지
 * @param description 설명
 * @param example 예시 값
 */
public record TermSpec(String name, TermType type, int length, int precision, int scale, String format,
		String pattern, MaskType mask, String codeGroup, boolean encrypted, String description, String example) {

	public static TermSpec text(String name, int length) {
		return new TermSpec(name, TermType.TEXT, length, 0, 0, "", "", MaskType.NONE, "", false, "", "");
	}

	public static TermSpec code(String name, int length, String codeGroup) {
		return new TermSpec(name, TermType.CODE, length, 0, 0, "", "", MaskType.NONE, codeGroup, false, "", "");
	}

	public static TermSpec number(String name, int precision, int scale) {
		return new TermSpec(name, TermType.NUMBER, 0, precision, scale, "", "", MaskType.NONE, "", false, "", "");
	}

	/** 날짜. Java 타입이 문자열이면 format으로 검사하고, 길이는 format 길이로 한다. */
	public static TermSpec date(String name, String format) {
		return new TermSpec(name, TermType.DATE, format.length(), 0, 0, format, "", MaskType.NONE, "", false, "", "");
	}

	/** 날짜와 시각. 보통 Java 타입은 Instant이고 JSON에서는 ISO-8601 문자열이다. */
	public static TermSpec dateTime(String name) {
		return new TermSpec(name, TermType.DATETIME, 0, 0, 0, "", "", MaskType.NONE, "", false, "", "");
	}

	public static TermSpec bool(String name) {
		return new TermSpec(name, TermType.BOOLEAN, 0, 0, 0, "", "", MaskType.NONE, "", false, "", "");
	}

	public static TermSpec uuid(String name) {
		return new TermSpec(name, TermType.UUID, 0, 0, 0, "", "", MaskType.NONE, "", false, "", "");
	}

	public TermSpec pattern(String pattern) {
		return new TermSpec(name, type, length, precision, scale, format, pattern, mask, codeGroup, encrypted, description, example);
	}

	public TermSpec mask(MaskType mask) {
		return new TermSpec(name, type, length, precision, scale, format, pattern, mask, codeGroup, encrypted, description, example);
	}

	public TermSpec encrypt() {
		return new TermSpec(name, type, length, precision, scale, format, pattern, mask, codeGroup, true, description, example);
	}

	public TermSpec description(String description) {
		return new TermSpec(name, type, length, precision, scale, format, pattern, mask, codeGroup, encrypted, description, example);
	}

	public TermSpec example(String example) {
		return new TermSpec(name, type, length, precision, scale, format, pattern, mask, codeGroup, encrypted, description, example);
	}
}
