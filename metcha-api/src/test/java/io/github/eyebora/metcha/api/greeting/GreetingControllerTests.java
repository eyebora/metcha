package io.github.eyebora.metcha.api.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GreetingControllerTests {

	@Autowired
	MockMvc mvc;

	@Test
	void v1ReturnsMessageOnly() throws Exception {
		mvc.perform(get("/api/v1/greetings").param("name", "metcha"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.message").value("Hello, metcha!"))
			.andExpect(jsonPath("$.name").doesNotExist());
	}

	@Test
	void v2ReturnsExtendedFields() throws Exception {
		mvc.perform(get("/api/v2/greetings").param("name", "metcha"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("metcha"))
			.andExpect(jsonPath("$.count").isNumber())
			.andExpect(jsonPath("$.at").exists());
	}

	@Test
	void nameDefaultsToWorld() throws Exception {
		mvc.perform(get("/api/v1/greetings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.message").value("Hello, world!"));
	}

	@Test
	void nameUpTo50BytesInUtf8() throws Exception {
		mvc.perform(get("/api/v1/greetings").param("name", "가".repeat(16))).andExpect(status().isOk());
	}

	@Test
	void tooLongNameIsRejected() throws Exception {
		mvc.perform(get("/api/v1/greetings").param("name", "가".repeat(17)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("name"))
			.andExpect(jsonPath("$.errors[0].message").value("이름은 50바이트(UTF-8) 이하여야 합니다. 현재 51바이트입니다."));
	}

	@Test
	void unsupportedVersionIsRejected() throws Exception {
		mvc.perform(get("/api/v9/greetings")).andExpect(status().isBadRequest());
	}
}
