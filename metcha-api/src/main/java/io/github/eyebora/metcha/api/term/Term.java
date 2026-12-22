package io.github.eyebora.metcha.api.term;

import static io.github.eyebora.metcha.api.support.meta.TermSpec.date;
import static io.github.eyebora.metcha.api.support.meta.TermSpec.dateTime;
import static io.github.eyebora.metcha.api.support.meta.TermSpec.number;
import static io.github.eyebora.metcha.api.support.meta.TermSpec.text;
import static io.github.eyebora.metcha.api.support.meta.TermSpec.uuid;

import io.github.eyebora.metcha.api.support.meta.MaskType;
import io.github.eyebora.metcha.api.support.meta.TermSpec;

/**
 * 표준 용어 사전. DTO·SVO 필드의 한글명, 길이, 형식, 마스킹 등은 모두 여기서 정한다.
 *
 * <p>필드에서는 {@code @Field(Term.PERSON_NAME)}처럼 참조만 한다.
 *
 * <p>길이는 바이트 수다. {@code metcha.meta.charset}(UTF-8, MS949, EUC-KR)으로 센다.
 * 예: 이름 50바이트는 UTF-8에서 한글 16자, MS949·EUC-KR에서 25자까지다.
 *
 * <p>Entity 필드도 같은 용어를 쓴다. DB 컬럼은 용어와 정확히 같게 만든다(EntityTermSchemaTests가 검사한다).
 * TEXT는 {@code varchar(길이)}, NUMBER는 {@code numeric(전체, 소수)}(19,0은 bigint, 10,0은 integer도 허용),
 * DATETIME은 {@code timestamp with time zone}, UUID는 {@code uuid}.
 */
public enum Term {

	// --- 시스템(BaseEntity) ---
	ID(uuid("ID").description("UUIDv7")),
	CREATED_BY(text("등록자 ID", 100)),
	CREATED_AT(dateTime("등록 일시")),
	UPDATED_BY(text("수정자 ID", 100)),
	UPDATED_AT(dateTime("수정 일시")),
	DELETED_BY(text("삭제자 ID", 100)),
	DELETED_AT(dateTime("삭제 일시")),

	// --- 공통 ---
	PERSON_NAME(text("이름", 50).mask(MaskType.NAME).example("홍길동")),
	PHONE_NUMBER(text("전화번호", 13).pattern("^\\d{2,3}-\\d{3,4}-\\d{4}$").mask(MaskType.PHONE).example("010-1234-5678")),
	EMAIL(text("이메일", 100).pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").mask(MaskType.EMAIL).example("metcha@example.com")),
	BIRTH_DATE(date("생년월일", "yyyyMMdd").mask(MaskType.ALL).example("19900101")),
	RRN(text("주민등록번호", 14).pattern("^\\d{6}-\\d{7}$").mask(MaskType.RRN).encrypt()),
	AMOUNT(number("금액", 15, 2).example("12000.50")),

	// --- 인사(greeting) ---
	GREETING_MESSAGE(text("인사말", 100).example("Hello, 홍길동!")),
	GREETING_COUNT(number("인사 횟수", 19, 0).description("이 이름으로 지금까지 인사받은 횟수")),
	GREETED_AT(dateTime("인사 시각"));

	private final TermSpec spec;

	Term(TermSpec spec) {
		this.spec = spec;
	}

	public TermSpec spec() {
		return spec;
	}
}
