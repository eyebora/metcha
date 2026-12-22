package io.github.eyebora.metcha.api.support.meta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Collection;
import java.util.regex.Pattern;

import io.github.eyebora.metcha.api.support.model.InDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * {@link InDto}를 {@link Field} 메타 정보로 검사한다. 컨트롤러 파라미터에 {@code @Valid}를 붙이면 실행된다.
 *
 * <p>검사 항목: 필수, 인코딩 가능 여부, 길이(바이트, {@link MetaCharset}), 정규식, 날짜 형식, 숫자 자릿수.
 * 오류 메시지는 용어의 한글명을 쓴다.
 */
public class FieldMetaValidator implements ConstraintValidator<InDto, Object> {

	private final MetaCharset charset;

	public FieldMetaValidator(MetaProperties properties) {
		this.charset = properties.charset();
	}

	@Override
	public boolean isValid(Object value, ConstraintValidatorContext context) {
		if (value == null) {
			return true;
		}
		boolean valid = true;
		context.disableDefaultConstraintViolation();
		for (FieldMeta meta : FieldMeta.of(value.getClass())) {
			String error = check(meta.spec(), meta.required(), meta.valueOf(value), charset);
			if (error != null) {
				valid = false;
				context.buildConstraintViolationWithTemplate(escape(error))
					.addPropertyNode(meta.field())
					.addConstraintViolation();
			}
		}
		return valid;
	}

	/** 오류가 없으면 null, 있으면 오류 메시지. */
	static String check(TermSpec spec, boolean required, Object value, MetaCharset charset) {
		String label = spec.name();
		if (isEmpty(value)) {
			return required ? Josa.eunNeun(label) + " 필수입니다." : null;
		}
		if (value instanceof CharSequence cs) {
			String s = cs.toString();
			if (!charset.canEncode(s)) {
				return label + "에 " + charset.displayName() + "로 표현할 수 없는 문자가 있습니다.";
			}
			if (spec.length() > 0 && charset.byteLength(s) > spec.length()) {
				return Josa.eunNeun(label) + " " + spec.length() + "바이트(" + charset.displayName() + ") 이하여야 합니다. 현재 "
						+ charset.byteLength(s) + "바이트입니다.";
			}
			if (!spec.pattern().isEmpty() && !Pattern.compile(spec.pattern()).matcher(s).matches()) {
				return label + "의 형식이 올바르지 않습니다.";
			}
			if (!spec.format().isEmpty() && !matchesDateFormat(spec, s)) {
				return Josa.eunNeun(label) + " " + spec.format() + " 형식이어야 합니다.";
			}
		}
		if (spec.type() == TermType.NUMBER && value instanceof Number n && !fitsDigits(spec, n)) {
			int integerDigits = spec.precision() - spec.scale();
			return (spec.scale() == 0)
					? Josa.eunNeun(label) + " " + integerDigits + "자리 이하의 정수여야 합니다."
					: Josa.eunNeun(label) + " 정수 " + integerDigits + "자리, 소수 " + spec.scale() + "자리 이하여야 합니다.";
		}
		return null;
	}

	private static boolean isEmpty(Object value) {
		return value == null || (value instanceof CharSequence cs && cs.toString().isBlank())
				|| (value instanceof Collection<?> c && c.isEmpty());
	}

	private static boolean matchesDateFormat(TermSpec spec, String s) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(spec.format().replace("yyyy", "uuuu"))
			.withResolverStyle(ResolverStyle.STRICT);
		try {
			if (spec.type() == TermType.DATETIME) {
				LocalDateTime.parse(s, formatter);
			}
			else {
				LocalDate.parse(s, formatter);
			}
			return true;
		}
		catch (DateTimeParseException ex) {
			return false;
		}
	}

	private static boolean fitsDigits(TermSpec spec, Number n) {
		BigDecimal d = new BigDecimal(n.toString()).stripTrailingZeros();
		int scale = Math.max(d.scale(), 0);
		int integerDigits = Math.max(d.precision() - d.scale(), 0);
		return scale <= spec.scale() && integerDigits <= spec.precision() - spec.scale();
	}

	/** Bean Validation 메시지 템플릿의 특수 문자를 이스케이프한다. */
	private static String escape(String message) {
		return message.replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}").replace("$", "\\$");
	}
}
