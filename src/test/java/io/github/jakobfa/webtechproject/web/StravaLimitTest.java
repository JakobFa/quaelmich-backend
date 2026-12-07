package io.github.jakobfa.webtechproject.web;

import static io.github.jakobfa.webtechproject.web.TestUsers.registerNewUser;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.client.HttpClientErrorException;

import io.github.jakobfa.webtechproject.integration.strava.StravaClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaAthlete;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.TokenResponse;

/** Strava erlaubt der App nur eine begrenzte Zahl verbundener Personen – hier eine */
@SpringBootTest(properties = "app.strava.max-athletes=1")
@AutoConfigureMockMvc
class StravaLimitTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StravaClient client;

	private ResultActions connect(String token) throws Exception {
		return mockMvc.perform(post("/me/strava").header("Authorization", token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{ \"code\": \"abc\", \"scope\": \"read,activity:read_all\" }"));
	}

	private ResultActions statusOf(String token) throws Exception {
		return mockMvc.perform(get("/me/strava").header("Authorization", token));
	}

	@Test
	void whenAllPlacesAreTakenOnlyConnectedUsersCanReconnect() throws Exception {
		when(client.exchangeCode("abc"))
				.thenReturn(new TokenResponse("acc", "ref", 4_000_000_000L, new StravaAthlete(99L, "Lina")));
		String first = registerNewUser(mockMvc);
		String second = registerNewUser(mockMvc);
		statusOf(second).andExpect(jsonPath("$.full").value(false));

		connect(first).andExpect(status().isOk()).andExpect(jsonPath("$.full").value(false));
		clearInvocations(client);

		statusOf(second).andExpect(jsonPath("$.full").value(true));
		connect(second).andExpect(status().isConflict());
		verify(client, never()).exchangeCode(anyString());
		connect(first).andExpect(status().isOk());

		// Platz wird frei
		mockMvc.perform(delete("/me/strava").header("Authorization", first)).andExpect(status().isNoContent());
		statusOf(second).andExpect(jsonPath("$.full").value(false));
	}

	@Test
	void reportsTheLimitWhenStravaItselfRefuses() throws Exception {
		when(client.exchangeCode("abc")).thenThrow(
				HttpClientErrorException.create(HttpStatus.FORBIDDEN, "Forbidden", null, null, null));

		connect(registerNewUser(mockMvc)).andExpect(status().isConflict());
	}

}
