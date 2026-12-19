package io.github.jakobfa.webtechproject.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Der Browser zeigt dem Frontend eine Antwort nur mit CORS-Headern. Fehlen sie bei 401, sieht das Frontend
 * "keine Antwort" statt "Login abgelaufen" und schickt nicht zur Anmeldung ("Plan lädt nicht").
 */
@SpringBootTest
@AutoConfigureMockMvc
class CorsTest {

	/** wie in src/test/resources/application.properties erlaubt */
	private static final String FRONTEND = "http://localhost:5173";

	@Autowired
	private MockMvc mvc;

	@Test
	void expiredLoginAnswers401WithCorsHeaders() throws Exception {
		mvc.perform(get("/me/plan").header("Origin", FRONTEND).header("Authorization", "Bearer abgelaufen"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
	}

	@Test
	void missingLoginAnswers401WithCorsHeaders() throws Exception {
		mvc.perform(get("/me/plan").header("Origin", FRONTEND))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
	}

	@Test
	void preflightAllowsTheFrontend() throws Exception {
		mvc.perform(options("/me/plan").header("Origin", FRONTEND).header("Access-Control-Request-Method", "PUT")
				.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
	}

	@Test
	void otherSitesGetNoCorsHeaders() throws Exception {
		mvc.perform(get("/workouts").header("Origin", "https://fremd.example"))
				.andExpect(status().isForbidden());
	}

	@Test
	void downloadFileNameStaysReadable() throws Exception {
		mvc.perform(get("/workouts").header("Origin", FRONTEND))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
				.andExpect(header().string("Access-Control-Expose-Headers", "Content-Disposition"));
	}

}
