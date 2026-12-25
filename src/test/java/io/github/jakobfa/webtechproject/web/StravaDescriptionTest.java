package io.github.jakobfa.webtechproject.web;

import static io.github.jakobfa.webtechproject.web.TestUsers.registerWithProfile;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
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
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.ActivityDetails;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.StravaAthlete;
import io.github.jakobfa.webtechproject.integration.strava.StravaClient.TokenResponse;
import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;
import io.github.jakobfa.webtechproject.service.WorkoutLibrary;

/** Bestätigte Trainings landen in der Strava-Beschreibung – nur auf Wunsch und nie bei Pendelfahrten */
@SpringBootTest
@AutoConfigureMockMvc
class StravaDescriptionTest {

	private static final long ACTIVITY = 4242L;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PlannedWorkoutRepository repository;

	@Autowired
	private ExtraRideRepository extraRides;

	@Autowired
	private WorkoutLibrary library;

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
	}

	private ResultActions connect(String scope) throws Exception {
		return mockMvc.perform(post("/me/strava").header("Authorization", token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{ \"code\": \"abc\", \"scope\": \"%s\" }".formatted(scope)));
	}

	private ResultActions confirm(boolean matchesPlan) throws Exception {
		return mockMvc.perform(put("/planned-workouts/" + plannedId + "/activity-confirmation")
				.header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
				.content("{ \"matchesPlan\": %s }".formatted(matchesPlan)));
	}

	private ResultActions setDescriptions(boolean enabled) throws Exception {
		return mockMvc.perform(put("/me/strava/descriptions").header("Authorization", token)
				.contentType(MediaType.APPLICATION_JSON).content("{ \"enabled\": %s }".formatted(enabled)));
	}

	private void stravaHas(String description, boolean commute) {
		stravaHas("Radfahrt am Abend", description, commute);
	}

	private void stravaHas(String name, String description, boolean commute) {
		when(client.activity("acc", ACTIVITY)).thenReturn(new ActivityDetails(ACTIVITY, name, description, commute));
	}

	@Test
	void writesTheConfirmedTrainingBelowTheOwnText() throws Exception {
		connect("read,activity:read_all,activity:write")
				.andExpect(jsonPath("$.canWriteActivities").value(true))
				.andExpect(jsonPath("$.writeDescriptions").value(true));
		stravaHas("Schöne Runde", false);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), argThat(text -> text
				.startsWith("Schöne Runde\n\n── quaelmich ──") && text.contains("gefahren 62 min / 48 TSS")
				&& text.endsWith("Plan von quaelmich.com")), argThat(title -> title != null
				&& !title.equals("Radfahrt am Abend")));
	}

	@Test
	void writesTheFestive500WithAllRidesUpToThatDay() throws Exception {
		connect("read,activity:read_all,activity:write");
		stravaHas("", false);
		PlannedWorkout planned = repository.findById(plannedId).orElseThrow();
		planned.setDate(LocalDate.of(2026, 12, 26));
		planned.setActualDistanceKm(60.4);
		repository.save(planned);
		Athlete athlete = planned.getPlan().getAthlete();
		extraRide(athlete, "strava-1", LocalDate.of(2026, 12, 23), 100.0); // zu früh
		extraRide(athlete, "strava-2", LocalDate.of(2026, 12, 24), 40.7);
		extraRide(athlete, "strava-3", LocalDate.of(2026, 12, 27), 80.0); // erst nach dieser Fahrt

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY),
				argThat(text -> text.startsWith("── quaelmich ──\nFestive 500: 101 von 500 km\n")),
				eq("Festive 500: 101 von 500 km"));
	}

	private String festiveRideWithTrainingTitle() {
		PlannedWorkout planned = repository.findById(plannedId).orElseThrow();
		planned.setDate(LocalDate.of(2026, 12, 25));
		planned.setActualDistanceKm(92.1);
		repository.save(planned);
		return library.resolve(planned.getWorkoutId(), planned.getDurationMinutes()).orElseThrow().getTitle();
	}

	@Test
	void festive500ReplacesTheTrainingTitleQuaelmichSetBefore() throws Exception {
		connect("read,activity:read_all,activity:write");
		stravaHas(festiveRideWithTrainingTitle(), "", false);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), anyString(),
				eq("Festive 500: 92 von 500 km"));
	}

	@Test
	void festive500UpdatesAnOlderCountInTheTitle() throws Exception {
		connect("read,activity:read_all,activity:write");
		festiveRideWithTrainingTitle();
		stravaHas("Festive 500: 40 von 500 km", "", false);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), anyString(),
				eq("Festive 500: 92 von 500 km"));
	}

	@Test
	void festive500KeepsATitleTheUserWroteHimself() throws Exception {
		connect("read,activity:read_all,activity:write");
		festiveRideWithTrainingTitle();
		stravaHas("Festive 500 mit Hendrik", "", false);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), anyString(), isNull());
	}

	private void extraRide(Athlete athlete, String activityId, LocalDate date, double distanceKm) {
		ExtraRide ride = new ExtraRide(athlete, activityId);
		ride.setDate(date);
		ride.setDistanceKm(distanceKm);
		extraRides.save(ride);
	}

	@Test
	void replacesStravasDefaultTitleWithTheNameOfTheTraining() throws Exception {
		connect("read,activity:read_all,activity:write");
		// fester Tag außerhalb der Festive 500, sonst hinge der Titel davon ab, wann der Test läuft
		PlannedWorkout planned = repository.findById(plannedId).orElseThrow();
		planned.setDate(LocalDate.of(2026, 12, 10));
		repository.save(planned);
		stravaHas("Radfahrt am Abend", "", false);

		confirm(true).andExpect(status().isOk());

		// mit der geplanten Dauer, wie in der App: der Titel hängt davon ab ("Grundlage 90 min" / "Grundlage 2 h")
		PlannedWorkout stored = repository.findById(plannedId).orElseThrow();
		String title = library.resolve(stored.getWorkoutId(), stored.getDurationMinutes()).orElseThrow().getTitle();
		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), anyString(), eq(title));
	}

	@Test
	void keepsATitleTheUserWroteHimself() throws Exception {
		connect("read,activity:read_all,activity:write");
		stravaHas("Become the Base Layer Slayer", "", false);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity(eq("acc"), eq(ACTIVITY), anyString(), isNull());
	}

	@Test
	void neverWritesIntoACommute() throws Exception {
		connect("read,activity:read_all,activity:write");
		stravaHas("Zur Arbeit", true);

		confirm(true).andExpect(status().isOk());

		verify(client, timeout(5000)).activity("acc", ACTIVITY);
		verify(client, after(500).never()).updateActivity(anyString(), anyLong(), any(), any());
	}

	@Test
	void rejectingTheRideRemovesTheBlock() throws Exception {
		connect("read,activity:read_all,activity:write");
		stravaHas("Schöne Runde\n\n── quaelmich ──\nGrundlage\nPlan von quaelmich.com", false);

		confirm(false).andExpect(status().isOk());

		verify(client, timeout(5000)).updateActivity("acc", ACTIVITY, "Schöne Runde", null);
	}

	@Test
	void switchedOffOrWithoutPermissionNothingIsWritten() throws Exception {
		connect("read,activity:read_all")
				.andExpect(jsonPath("$.canWriteActivities").value(false))
				.andExpect(jsonPath("$.writeDescriptions").value(false));
		setDescriptions(true).andExpect(status().isConflict());
		stravaHas("", false);

		confirm(true).andExpect(status().isOk());

		verify(client, after(500).never()).activity(anyString(), anyLong());
	}

	@Test
	void canBeSwitchedOff() throws Exception {
		connect("read,activity:read_all,activity:write");
		setDescriptions(false).andExpect(status().isOk()).andExpect(jsonPath("$.writeDescriptions").value(false));

		confirm(true).andExpect(status().isOk());

		verify(client, after(500).never()).activity(anyString(), anyLong());
	}

}
