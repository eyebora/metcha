package io.github.eyebora.metcha.api.support.meta;

/** 한글 조사 선택. */
final class Josa {

	private Josa() {
	}

	/** 받침이 있으면 "은", 없으면 "는"을 붙인다. 한글이 아니면 "은(는)". 예: 이름은, 이메일은, 인사 횟수는 */
	static String eunNeun(String word) {
		if (word.isEmpty()) {
			return word;
		}
		char last = word.charAt(word.length() - 1);
		if (last < 0xAC00 || last > 0xD7A3) {
			return word + "은(는)";
		}
		return word + (((last - 0xAC00) % 28 != 0) ? "은" : "는");
	}
}
