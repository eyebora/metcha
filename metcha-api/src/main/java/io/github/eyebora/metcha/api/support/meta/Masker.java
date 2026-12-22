package io.github.eyebora.metcha.api.support.meta;

import java.lang.reflect.RecordComponent;
import java.util.StringJoiner;

/**
 * 개인정보 마스킹.
 *
 * <p>마스킹 대상 필드가 있는 DTO·SVO는 toString을 이렇게 바꾼다(ArchitectureTests가 검사한다).
 *
 * <pre>
 * &#64;Override
 * public String toString() {
 * 	return Masker.toString(this);
 * }
 * </pre>
 */
public final class Masker {

	private Masker() {
	}

	/** record를 {@code 이름[필드=값, ...]} 형태로 만들되, 마스킹 대상 값은 가린다. */
	public static String toString(Record record) {
		StringJoiner joiner = new StringJoiner(", ", record.getClass().getSimpleName() + "[", "]");
		for (RecordComponent c : record.getClass().getRecordComponents()) {
			Object value;
			try {
				value = c.getAccessor().invoke(record);
			}
			catch (ReflectiveOperationException ex) {
				value = "?";
			}
			Field f = c.getAnnotation(Field.class);
			MaskType type = (f != null) ? f.value().spec().mask() : MaskType.NONE;
			joiner.add(c.getName() + "=" + mask(type, value));
		}
		return joiner.toString();
	}

	public static String mask(MaskType type, Object value) {
		if (value == null) {
			return "null";
		}
		String s = value.toString();
		if (s.isEmpty()) {
			return s;
		}
		return switch (type) {
			case NONE -> s;
			case NAME -> maskName(s);
			case PHONE -> maskDigits(s, 3, 4);
			case RRN -> maskDigits(s, 7, 0);
			case ACCOUNT -> maskDigits(s, 0, 4);
			case CARD -> maskDigits(s, 4, 4);
			case EMAIL -> maskEmail(s);
			case ALL -> "****";
		};
	}

	private static String maskName(String s) {
		int[] cp = s.codePoints().toArray();
		if (cp.length == 1) {
			return "*";
		}
		StringBuilder sb = new StringBuilder().appendCodePoint(cp[0]);
		if (cp.length == 2) {
			return sb.append('*').toString();
		}
		sb.append("*".repeat(cp.length - 2));
		return sb.appendCodePoint(cp[cp.length - 1]).toString();
	}

	/** 숫자만 세어 앞 head자리, 뒤 tail자리를 남기고 나머지 숫자를 *로 바꾼다. 구분자는 그대로 둔다. */
	private static String maskDigits(String s, int head, int tail) {
		long digits = s.chars().filter(Character::isDigit).count();
		StringBuilder sb = new StringBuilder(s.length());
		int index = 0;
		for (char ch : s.toCharArray()) {
			if (Character.isDigit(ch)) {
				boolean keep = index < head || index >= digits - tail;
				sb.append(keep ? ch : '*');
				index++;
			}
			else {
				sb.append(ch);
			}
		}
		return sb.toString();
	}

	private static String maskEmail(String s) {
		int at = s.indexOf('@');
		if (at <= 0) {
			return maskName(s);
		}
		String local = s.substring(0, at);
		int keep = Math.min(2, local.length());
		return local.substring(0, keep) + "*".repeat(local.length() - keep) + s.substring(at);
	}
}
