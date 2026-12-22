package io.github.eyebora.metcha.api.support.meta;

import static io.github.eyebora.metcha.api.support.meta.MetaCharset.EUC_KR;
import static io.github.eyebora.metcha.api.support.meta.MetaCharset.MS949;
import static io.github.eyebora.metcha.api.support.meta.MetaCharset.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import io.github.eyebora.metcha.api.term.Term;

class FieldMetaValidatorTests {

	static final TermSpec SIZE_6 = TermSpec.text("이름", 6);

	static String check(TermSpec spec, Object value, MetaCharset charset) {
		return FieldMetaValidator.check(spec, false, value, charset);
	}

	@Test
	void lengthIsBytesOfConfiguredCharset() {
		// size=6: UTF-8은 한글 2자, MS949·EUC-KR은 3자
		assertThat(check(SIZE_6, "가나", UTF_8)).isNull();
		assertThat(check(SIZE_6, "가나다", UTF_8)).isEqualTo("이름은 6바이트(UTF-8) 이하여야 합니다. 현재 9바이트입니다.");
		assertThat(check(SIZE_6, "가나다", MS949)).isNull();
		assertThat(check(SIZE_6, "가나다라", MS949)).isEqualTo("이름은 6바이트(MS949) 이하여야 합니다. 현재 8바이트입니다.");
		assertThat(check(SIZE_6, "가나다", EUC_KR)).isNull();
		assertThat(check(SIZE_6, "가나다라", EUC_KR)).isNotNull();
		assertThat(check(SIZE_6, "abcdef", UTF_8)).isNull();
		assertThat(check(SIZE_6, "abcdefg", EUC_KR)).isNotNull();
	}

	@Test
	void eucKrRejectsCharactersOutsideKsX1001() {
		assertThat(check(SIZE_6, "똠", EUC_KR)).isEqualTo("이름에 EUC-KR로 표현할 수 없는 문자가 있습니다.");
		assertThat(check(SIZE_6, "똠", MS949)).isNull();
		assertThat(check(SIZE_6, "똠", UTF_8)).isNull();
	}

	@Test
	void required() {
		assertThat(FieldMetaValidator.check(SIZE_6, true, null, UTF_8)).isEqualTo("이름은 필수입니다.");
		assertThat(FieldMetaValidator.check(SIZE_6, true, "  ", UTF_8)).isEqualTo("이름은 필수입니다.");
		assertThat(FieldMetaValidator.check(Term.EMAIL.spec(), true, null, UTF_8)).isEqualTo("이메일은 필수입니다.");
		assertThat(FieldMetaValidator.check(Term.GREETING_COUNT.spec(), true, null, UTF_8)).isEqualTo("인사 횟수는 필수입니다.");
		assertThat(FieldMetaValidator.check(SIZE_6, false, null, UTF_8)).isNull();
	}

	@Test
	void pattern() {
		assertThat(check(Term.PHONE_NUMBER.spec(), "010-1234-5678", UTF_8)).isNull();
		assertThat(check(Term.PHONE_NUMBER.spec(), "01012345678", UTF_8)).isEqualTo("전화번호의 형식이 올바르지 않습니다.");
	}

	@Test
	void dateFormat() {
		assertThat(check(Term.BIRTH_DATE.spec(), "19900101", UTF_8)).isNull();
		assertThat(check(Term.BIRTH_DATE.spec(), "19900230", UTF_8)).isEqualTo("생년월일은 yyyyMMdd 형식이어야 합니다.");
		assertThat(check(Term.BIRTH_DATE.spec(), "1990-01-01", UTF_8)).isNotNull();
	}

	@Test
	void numberDigits() {
		TermSpec amount = Term.AMOUNT.spec(); // 15, 2
		assertThat(check(amount, new BigDecimal("1234567890123.45"), UTF_8)).isNull();
		assertThat(check(amount, new BigDecimal("12345678901234"), UTF_8))
			.isEqualTo("금액은 정수 13자리, 소수 2자리 이하여야 합니다.");
		assertThat(check(amount, new BigDecimal("1.234"), UTF_8)).isNotNull();
		assertThat(check(amount, new BigDecimal("1.200"), UTF_8)).isNull();
		assertThat(check(TermSpec.number("수량", 3, 0), 1000, UTF_8)).isEqualTo("수량은 3자리 이하의 정수여야 합니다.");
	}

	@Test
	void josa() {
		assertThat(Josa.eunNeun("이름")).isEqualTo("이름은");
		assertThat(Josa.eunNeun("인사 횟수")).isEqualTo("인사 횟수는");
		assertThat(Josa.eunNeun("ID")).isEqualTo("ID은(는)");
	}
}
