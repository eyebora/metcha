package io.github.eyebora.metcha.api.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** metcha.meta.charset=EUC-KR이면 완성형 2,350자 밖의 한글은 받지 않는다. */
@SpringBootTest(properties = "metcha.meta.charset=EUC-KR")
@AutoConfigureMockMvc
class GreetingControllerEucKrTests {

	@Autowired
	MockMvc mvc;

	@Test
	void rejectsCharactersOutsideEucKr() throws Exception {
		mvc.perform(get("/api/v1/greetings").param("name", "가".repeat(25))).andExpect(status().isOk());
		mvc.perform(get("/api/v1/greetings").param("name", "똠"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].message").value("이름에 EUC-KR로 표현할 수 없는 문자가 있습니다."));
	}
}
