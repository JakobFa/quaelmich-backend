package io.github.jakobfa.webtechproject.web;

import static io.github.jakobfa.webtechproject.web.TestUsers.registerWithProfile;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.client.RestClientException;

import com.jayway.jsonpath.JsonPath;

import io.github.jakobfa.webtechproject.integration.strava.StravaClient;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.ActivityDetails;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaAthlete;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.TokenResponse;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;

/** Puls, Leistung und Kalorien der gefahrenen Einheit fürs Story-Overlay – frisch aus Strava, fehlende Werte leer */
@SpringBootTest
@AutoConfigureMockMvc
class RideDetailsTest {

	private static final long ACTIVITY = 4343L;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PlannedWorkoutRepository repository;

	@MockitoBean
	private StravaClient client;

	private String token;
	private long plannedId;

	@BeforeEach
	void planWithLinkedStravaRide() throws Exception {
		token = registerWithProfile(mockMvc);
		String plan = mockMvc.perform(post("/me/plan").header("Authorization", token)).andReturn().getResponse()
				.getContentAsString();
		plannedId = ((Number) JsonPath.read(plan, "$.workouts[0].id")).longValue();
		PlannedWorkout planned = repository.findById(plannedId).orElseThrow();
		planned.setActivityId("strava-" + ACTIVITY);
		planned.setCompleted(true);
		planned.setActualDurationMinutes(62);
		planned.setActualTss(48);
		repository.save(planned);

		when(client.exchangeCode("abc")).thenReturn(new TokenResponse("acc", "ref", 4_000_000_000L,
				new StravaAthlete(99L, "Jakob")));
		mockMvc.perform(post("/me/strava").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
				.content("{ \"code\": \"abc\", \"scope\": \"read,activity:read_all\" }")).andExpect(status().isOk());
	}

	private ResultActions details() throws Exception {
		return mockMvc.perform(get("/planned-workouts/" + plannedId + "/ride-details").header("Authorization", token));
	}

	@Test
	void returnsHeartRatePowerAndCaloriesRounded() throws Exception {
		when(client.activity("acc", ACTIVITY)).thenReturn(new ActivityDetails(ACTIVITY, "Rolle", "", false, 141.6,
				172.0, 203.4, true, 655.2, 610.0));

		details().andExpect(status().isOk())
				.andExpect(jsonPath("$.averageHeartRate").value(142))
				.andExpect(jsonPath("$.maxHeartRate").value(172))
				.andExpect(jsonPath("$.averageWatts").value(203))
				.andExpect(jsonPath("$.calories").value(655));
	}

	@Test
	void leavesOutEstimatedPowerAndTakesTheWorkWhenStravaHasNoCalories() throws Exception {
		when(client.activity("acc", ACTIVITY)).thenReturn(new ActivityDetails(ACTIVITY, "Rolle", "", false, null,
				null, 180.0, false, 0.0, 540.4));

		details().andExpect(status().isOk())
				.andExpect(jsonPath("$.averageHeartRate").doesNotExist())
				.andExpect(jsonPath("$.averageWatts").doesNotExist())
				.andExpect(jsonPath("$.calories").value(540));
	}

	@Test
	void isEmptyWithoutValuesOrWhenStravaFails() throws Exception {
		when(client.activity("acc", ACTIVITY)).thenReturn(new ActivityDetails(ACTIVITY, "Rolle", "", false));
		details().andExpect(status().isNoContent());

		when(client.activity(anyString(), anyLong())).thenThrow(new RestClientException("weg"));
		details().andExpect(status().isNoContent());
	}

	@Test
	void onlyForTheOwnWorkout() throws Exception {
		String other = registerWithProfile(mockMvc);
		mockMvc.perform(get("/planned-workouts/" + plannedId + "/ride-details").header("Authorization", other))
				.andExpect(status().isNotFound());
	}

}
