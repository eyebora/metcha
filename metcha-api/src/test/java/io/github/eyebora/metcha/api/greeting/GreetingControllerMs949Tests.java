package io.github.eyebora.metcha.api.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** metcha.meta.charset=MS949이면 한글 한 글자를 2바이트로 센다. */
@SpringBootTest(properties = "metcha.meta.charset=MS949")
@AutoConfigureMockMvc
class GreetingControllerMs949Tests {

	@Autowired
	MockMvc mvc;

	@Test
	void nameUpTo25HangulInMs949() throws Exception {
		mvc.perform(get("/api/v1/greetings").param("name", "가".repeat(25))).andExpect(status().isOk());
		mvc.perform(get("/api/v1/greetings").param("name", "가".repeat(26)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].message").value("이름은 50바이트(MS949) 이하여야 합니다. 현재 52바이트입니다."));
	}

	@Test
	void metaReportsCharset() throws Exception {
		mvc.perform(get("/api/v1/meta/models/GreetingInDto")).andExpect(jsonPath("$.charset").value("MS949"));
	}
}
