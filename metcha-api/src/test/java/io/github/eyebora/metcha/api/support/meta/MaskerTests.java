package io.github.eyebora.metcha.api.support.meta;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.github.eyebora.metcha.api.term.Term;

class MaskerTests {

	@Test
	void maskTypes() {
		assertThat(Masker.mask(MaskType.NAME, "홍길동")).isEqualTo("홍*동");
		assertThat(Masker.mask(MaskType.NAME, "홍길")).isEqualTo("홍*");
		assertThat(Masker.mask(MaskType.NAME, "남궁민수")).isEqualTo("남**수");
		assertThat(Masker.mask(MaskType.PHONE, "010-1234-5678")).isEqualTo("010-****-5678");
		assertThat(Masker.mask(MaskType.RRN, "900101-1234567")).isEqualTo("900101-1******");
		assertThat(Masker.mask(MaskType.ACCOUNT, "123-456-789012")).isEqualTo("***-***-**9012");
		assertThat(Masker.mask(MaskType.CARD, "1234-5678-9012-3456")).isEqualTo("1234-****-****-3456");
		assertThat(Masker.mask(MaskType.EMAIL, "metcha@example.com")).isEqualTo("me****@example.com");
		assertThat(Masker.mask(MaskType.ALL, "19900101")).isEqualTo("****");
		assertThat(Masker.mask(MaskType.NONE, "그대로")).isEqualTo("그대로");
		assertThat(Masker.mask(MaskType.NAME, null)).isEqualTo("null");
	}

	record Sample(@Field(Term.PERSON_NAME) String name, @Field(Term.PHONE_NUMBER) String phone, int age) {
	}

	@Test
	void recordToString() {
		assertThat(Masker.toString(new Sample("홍길동", "010-1234-5678", 30)))
			.isEqualTo("Sample[name=홍*동, phone=010-****-5678, age=30]");
	}
}
