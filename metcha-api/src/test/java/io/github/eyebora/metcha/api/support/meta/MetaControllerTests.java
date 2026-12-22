package io.github.eyebora.metcha.api.support.meta;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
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
class MetaControllerTests {

	@Autowired
	MockMvc mvc;

	@Test
	void modelInAllVersions() throws Exception {
		for (String v : new String[] { "v1", "v2" }) {
			mvc.perform(get("/api/" + v + "/meta/models/GreetingInDto"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.charset").value("UTF-8"))
				.andExpect(jsonPath("$.fields[0].field").value("name"))
				.andExpect(jsonPath("$.fields[0].label").value("이름"))
				.andExpect(jsonPath("$.fields[0].length").value(50))
				.andExpect(jsonPath("$.fields[0].mask").value("NAME"));
		}
	}

	@Test
	void modelsListOnlyApplicationDtos() throws Exception {
		mvc.perform(get("/api/v1/meta/models"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].name", hasItem("GreetingOutDtoV2")))
			.andExpect(jsonPath("$[*].name", not(hasItem("GreetingInSvo"))))
			.andExpect(jsonPath("$[*].name", not(hasItem("ModelOutDto"))));
	}

	@Test
	void svoAndUnknownModelsAreNotFound() throws Exception {
		mvc.perform(get("/api/v1/meta/models/GreetingInSvo")).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/meta/models/Nope")).andExpect(status().isNotFound());
	}

	@Test
	void termsHideEncryptedFlag() throws Exception {
		mvc.perform(get("/api/v1/meta/terms"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.term == 'RRN')].label").value("주민등록번호"))
			.andExpect(jsonPath("$[0].encrypted").doesNotExist());
	}
}
