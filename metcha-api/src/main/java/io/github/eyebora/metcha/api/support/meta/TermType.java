package io.github.eyebora.metcha.api.support.meta;

/** 용어의 값 종류. */
public enum TermType {
	/** 문자열. 길이는 문자 수 기준. */
	TEXT,
	/** 공통코드 값(문자열). */
	CODE,
	/** 숫자. 자릿수는 precision(전체), scale(소수). */
	NUMBER,
	/** 날짜. 문자열이면 format 형식으로 검사한다. */
	DATE,
	/** 날짜와 시각. 문자열이면 format 형식으로 검사한다. */
	DATETIME,
	/** 참/거짓. */
	BOOLEAN,
	/** UUID. DB 컬럼은 uuid. */
	UUID
}
