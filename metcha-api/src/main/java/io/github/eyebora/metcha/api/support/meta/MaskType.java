package io.github.eyebora.metcha.api.support.meta;

/** 개인정보 마스킹 유형. 로그와 toString에 쓴다. 규칙은 {@link Masker}에 있다. */
public enum MaskType {
	/** 가리지 않는다. */
	NONE,
	/** 이름: 홍길동 → 홍*동, 홍길 → 홍* */
	NAME,
	/** 전화번호: 앞 3자리와 뒤 4자리만 보인다. 010-1234-5678 → 010-****-5678 */
	PHONE,
	/** 주민등록번호: 앞 7자리만 보인다. 900101-1234567 → 900101-1****** */
	RRN,
	/** 계좌번호: 뒤 4자리만 보인다. */
	ACCOUNT,
	/** 카드번호: 앞 4자리와 뒤 4자리만 보인다. */
	CARD,
	/** 이메일: 아이디 앞 2자만 보인다. metcha@example.com → me****@example.com */
	EMAIL,
	/** 모두 가린다. */
	ALL
}
