package io.github.jakobfa.webtechproject.web;

import static io.github.jakobfa.webtechproject.web.TestUsers.registerWithProfile;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;

/** Story-Overlay einer Zusatzfahrt: Strecke und Stand der Festive 500 */
@SpringBootTest
@AutoConfigureMockMvc
class ExtraRideOverlayTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PlannedWorkoutRepository workouts;

	@Autowired
	private ExtraRideRepository extraRides;

	@MockitoBean
	private StravaService strava;

	private String token;
	private long rideId;

	@BeforeEach
	void extraRideOnChristmasEve() throws Exception {
		token = registerWithProfile(mockMvc);
		String plan = mockMvc.perform(post("/me/plan").header("Authorization", token)).andReturn().getResponse()
				.getContentAsString();
		long plannedId = ((Number) JsonPath.read(plan, "$.workouts[0].id")).longValue();
		ExtraRide ride = new ExtraRide(workouts.findById(plannedId).orElseThrow().getPlan().getAthlete(), "strava-77");
		ride.setDate(LocalDate.of(2026, 12, 24));
		ride.setDistanceKm(36.0);
		rideId = extraRides.save(ride).getId();
	}

	@Test
	void deliversTheRouteOfAnExtraRide() throws Exception {
		List<double[]> points = IntStream.range(0, 50).mapToObj(i -> new double[] { 52.5 + i * 0.001, 13.4 })
				.toList();
		when(strava.route(any(), eq(77L))).thenReturn(Optional.of(points));

		mockMvc.perform(get("/me/extra-rides/" + rideId + "/route").header("Authorization", token))
				.andExpect(status().isOk()).andExpect(jsonPath("$.points[0][0]").value(52.5));
	}

	@Test
	void withoutGpsThereIsNoContent() throws Exception {
		when(strava.route(any(), anyLong())).thenReturn(Optional.of(List.of()));

		mockMvc.perform(get("/me/extra-rides/" + rideId + "/route").header("Authorization", token))
				.andExpect(status().isNoContent());
	}

	@Test
	void ridesOfOthersStayHidden() throws Exception {
		mockMvc.perform(get("/me/extra-rides/" + rideId + "/route").header("Authorization",
				registerWithProfile(mockMvc))).andExpect(status().isNotFound());
	}

	@Test
	void festive500OnlyOnItsDays() throws Exception {
		mockMvc.perform(get("/me/festive-500?day=2026-12-25").header("Authorization", token))
				.andExpect(status().isOk()).andExpect(jsonPath("$.riddenKm").value(36))
				.andExpect(jsonPath("$.goalKm").value(500));
		mockMvc.perform(get("/me/festive-500?day=2026-12-23").header("Authorization", token))
				.andExpect(status().isNoContent());
	}

}
