package io.github.jakobfa.webtechproject.web;

import static io.github.jakobfa.webtechproject.web.TestUsers.registerNewUser;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import io.github.jakobfa.webtechproject.integration.strava.StravaClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaAthlete;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaRoute;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.TokenResponse;

/** Eigene Runden: GPX-Runden speichern und löschen, Strava-Routen lesen. Strava ist eine Attrappe. */
@SpringBootTest
@AutoConfigureMockMvc
class OutdoorRouteTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StravaClient client;

	private ResultActions saveRoute(String token, String json) throws Exception {
		return mockMvc.perform(post("/me/routes").header("Authorization", token)
				.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static final String HOME_LOOP = """
			{ "name": "Hausrunde", "distanceMeters": 52340, "elevationGainMeters": 410, "surface": "GRAVEL" }
			""";

	@Test
	void savesListsAndDeletesGpxRoutes() throws Exception {
		String token = registerNewUser(mockMvc);
		String body = saveRoute(token, HOME_LOOP).andExpect(status().isCreated())
				.andExpect(jsonPath("$.source").value("GPX"))
				.andExpect(jsonPath("$.distanceKm").value(52.3))
				.andExpect(jsonPath("$.elevationGainMeters").value(410))
				.andExpect(jsonPath("$.surface").value("GRAVEL"))
				.andReturn().getResponse().getContentAsString();
		String id = JsonPath.read(body, "$.id");

		mockMvc.perform(get("/me/routes").header("Authorization", token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stravaConnected").value(false))
				.andExpect(jsonPath("$.routes", hasSize(1)))
				.andExpect(jsonPath("$.routes[0].name").value("Hausrunde"));

		// andere sehen sie nicht und können sie nicht löschen
		String other = registerNewUser(mockMvc);
		mockMvc.perform(get("/me/routes").header("Authorization", other)).andExpect(jsonPath("$.routes", hasSize(0)));
		String dbId = id.replace("gpx-", "");
		mockMvc.perform(delete("/me/routes/" + dbId).header("Authorization", other)).andExpect(status().isNotFound());

		mockMvc.perform(delete("/me/routes/" + dbId).header("Authorization", token)).andExpect(status().isNoContent());
		mockMvc.perform(get("/me/routes").header("Authorization", token)).andExpect(jsonPath("$.routes", hasSize(0)));
	}

	@Test
	void rejectsNonsense() throws Exception {
		String token = registerNewUser(mockMvc);
		saveRoute(token, """
				{ "name": "", "distanceMeters": 52340, "elevationGainMeters": 410, "surface": "ROAD" }
				""").andExpect(status().isBadRequest());
		saveRoute(token, """
				{ "name": "Weltreise", "distanceMeters": 5000000, "elevationGainMeters": 410, "surface": "ROAD" }
				""").andExpect(status().isBadRequest());
		saveRoute(token, """
				{ "name": "Ohne Untergrund", "distanceMeters": 40000, "elevationGainMeters": 100 }
				""").andExpect(status().isBadRequest());
	}

	@Test
	void stopsAtTheLimit() throws Exception {
		String token = registerNewUser(mockMvc);
		for (int i = 0; i < 50; i++) {
			saveRoute(token, HOME_LOOP).andExpect(status().isCreated());
		}
		saveRoute(token, HOME_LOOP).andExpect(status().isConflict());
	}

	@Test
	void readsBikeRoutesFromStravaAndCachesThem() throws Exception {
		String token = registerNewUser(mockMvc);
		when(client.exchangeCode("abc"))
				.thenReturn(new TokenResponse("tok", "ref", 4_000_000_000L, new StravaAthlete(99L, "Jakob")));
		mockMvc.perform(post("/me/strava").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
				.content("{ \"code\": \"abc\", \"scope\": \"read,activity:read_all,profile:read_all\" }"))
				.andExpect(status().isOk());
		when(client.listRoutes(eq("tok"), eq(99L), eq(1), anyInt())).thenReturn(List.of(
				new StravaRoute("111", "Rennradrunde", 61234.0, 520.4, 1, 1, true, false),
				new StravaRoute("222", "Schotter am See", 45100.0, 180.0, 6, 3, false, false),
				new StravaRoute("333", "Laufrunde", 10000.0, 40.0, 2, null, false, false)));

		mockMvc.perform(get("/me/routes").header("Authorization", token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stravaConnected").value(true))
				.andExpect(jsonPath("$.stravaPrivateRoutes").value(false))
				.andExpect(jsonPath("$.routes", hasSize(2)))
				.andExpect(jsonPath("$.routes[0].id").value("strava-111"))
				.andExpect(jsonPath("$.routes[0].surface").value("ROAD"))
				.andExpect(jsonPath("$.routes[0].distanceKm").value(61.2))
				.andExpect(jsonPath("$.routes[0].elevationGainMeters").value(520))
				.andExpect(jsonPath("$.routes[0].url").value("https://www.strava.com/routes/111"))
				.andExpect(jsonPath("$.routes[0].starred").value(true))
				.andExpect(jsonPath("$.routes[1].surface").value("GRAVEL"));

		// zweiter Abruf aus dem Zwischenspeicher, "Neu laden" fragt Strava wieder
		mockMvc.perform(get("/me/routes").header("Authorization", token)).andExpect(status().isOk());
		verify(client, times(1)).listRoutes(eq("tok"), anyLong(), eq(1), anyInt());
		mockMvc.perform(post("/me/routes/strava/refresh").header("Authorization", token)).andExpect(status().isOk());
		verify(client, times(2)).listRoutes(eq("tok"), anyLong(), eq(1), anyInt());
	}

	@Test
	void saysWhenPrivateRoutesAreIncluded() throws Exception {
		String token = registerNewUser(mockMvc);
		when(client.exchangeCode("xyz"))
				.thenReturn(new TokenResponse("tok2", "ref", 4_000_000_000L, new StravaAthlete(77L, "Kim")));
		mockMvc.perform(post("/me/strava").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
				.content("{ \"code\": \"xyz\", \"scope\": \"read,read_all,activity:read_all\" }"))
				.andExpect(status().isOk());
		when(client.listRoutes(eq("tok2"), eq(77L), anyInt(), anyInt())).thenReturn(List.of());
		mockMvc.perform(get("/me/routes").header("Authorization", token))
				.andExpect(jsonPath("$.stravaPrivateRoutes").value(true))
				.andExpect(jsonPath("$.stravaFailed").value(false));
	}

}
