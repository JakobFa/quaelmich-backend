package io.github.jakobfa.webtechproject.integration.intervals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.Sport;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;
import io.github.jakobfa.webtechproject.service.FormService;
import io.github.jakobfa.webtechproject.service.WorkoutLibrary;

/** Startwert der Formkurve: Vorgeschichte holen, nachrücken, Lücken füllen – ohne Datenbank und Netzwerk */
class LoadAnchorServiceTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);
	private static final LocalDate TARGET = TODAY.minusDays(LoadAnchorService.ANCHOR_LAG_DAYS);
	private static final LocalDate WINDOW_START = TODAY.minusDays(ActivityImportService.DAYS_BACK);
	private static final IntervalsCredentials CREDENTIALS = new IntervalsCredentials("geheim", "i42");

	private final IntervalsIcuClient intervals = mock(IntervalsIcuClient.class);
	private final StravaService strava = mock(StravaService.class);
	private final PlannedWorkoutRepository plannedWorkouts = mock(PlannedWorkoutRepository.class);
	private final ExtraRideRepository extraRides = mock(ExtraRideRepository.class);
	private final WorkoutLibrary library = new WorkoutLibrary();
	private final LoadAnchorService service = new LoadAnchorService(intervals, strava, plannedWorkouts, extraRides,
			new FormService(null, null, null, library, null));
	private Athlete athlete;

	@BeforeEach
	void athlete() {
		athlete = new Athlete();
		athlete.setId(7L);
		athlete.setFtp(280);
		when(plannedWorkouts.findByPlanAthleteIdAndDateBetween(anyLong(), any(), any())).thenReturn(List.of());
		when(extraRides.findByAthleteIdAndDateBetween(anyLong(), any(), any())).thenReturn(List.of());
	}

	private static RecordedActivity ride(String id, LocalDate date, int tss) {
		return new RecordedActivity(id, Sport.RIDE, date.atTime(9, 0), 3 * 3600, 90_000.0, tss, false, false, false);
	}

	/** Täglich eine Fahrt mit diesem TSS über den ganzen Zeitraum */
	private static List<RecordedActivity> dailyRides(String prefix, LocalDate from, LocalDate to, int tss) {
		List<RecordedActivity> rides = new ArrayList<>();
		for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
			rides.add(ride(prefix + date, date, tss));
		}
		return rides;
	}

	@Test
	void theFirstAnchorCountsTheHistoryBeforeThePlan() {
		// viel gefahren, bevor es quaelmich gab: täglich ~60 TSS
		when(strava.historyRides(eq(1L), any(), eq(WINDOW_START.minusDays(1)), any(), any())).thenAnswer(
				call -> Optional.of(dailyRides("strava-", call.getArgument(1), call.getArgument(2), 60)));

		service.refresh(athlete, 1L, Optional.empty(), true, TODAY);

		var anchor = FormService.anchorOf(athlete);
		assertThat(anchor.date()).isEqualTo(TARGET);
		// danach (im Importfenster bis zum Stichtag) nichts gespeichert → Fitness etwas gesunken, aber weit über 0
		assertThat(anchor.fitness()).isBetween(35.0, 60.0);
		assertThat(anchor.fatigue()).isLessThan(anchor.fitness());
	}

	@Test
	void aBeginnerWithoutHistoryStartsAtZero() {
		when(strava.historyRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.of(List.of()));

		service.refresh(athlete, 1L, Optional.empty(), true, TODAY);

		assertThat(FormService.anchorOf(athlete).fitness()).isZero();
	}

	@Test
	void whenASourceFailsTheOldAnchorStays() {
		when(intervals.listActivities(any(), any(), any())).thenThrow(new RestClientException("weg"));

		service.refresh(athlete, 1L, Optional.of(CREDENTIALS), false, TODAY);

		assertThat(FormService.anchorOf(athlete)).isNull();
	}

	@Test
	void aFreshAnchorIsLeftAlone() {
		FormService.store(athlete, new FormService.LoadAnchor(TARGET.minusDays(3), 40, 50));

		service.refresh(athlete, 1L, Optional.of(CREDENTIALS), true, TODAY);

		assertThat(FormService.anchorOf(athlete).date()).isEqualTo(TARGET.minusDays(3));
		verify(plannedWorkouts, never()).findByPlanAthleteIdAndDateBetween(anyLong(), any(), any());
	}

	@Test
	void insideTheImportWindowTheAnchorMovesOnWithStoredDataOnly() {
		LocalDate old = WINDOW_START.plusDays(2);
		FormService.store(athlete, new FormService.LoadAnchor(old, 40, 50));
		PlannedWorkout ridden = new PlannedWorkout(old.plusDays(3), library.findById(5L).orElseThrow(), null,
				Phase.BASE);
		ridden.setActualTss(100);
		when(plannedWorkouts.findByPlanAthleteIdAndDateBetween(7L, old.plusDays(1), TARGET))
				.thenReturn(List.of(ridden));

		service.refresh(athlete, 1L, Optional.of(CREDENTIALS), true, TODAY);

		var anchor = FormService.anchorOf(athlete);
		assertThat(anchor.date()).isEqualTo(TARGET);
		assertThat(anchor.fitness()).isBetween(30.0, 42.0);
		verify(intervals, never()).listActivities(any(), any(), any());
		verify(strava, never()).historyRides(any(), any(), any(), any(), any());
	}

	@Test
	void aRideFromBothSourcesAndStoredCountsOnce() {
		LocalDate day = WINDOW_START.minusDays(5);
		FormService.store(athlete, new FormService.LoadAnchor(day.minusDays(1), 0, 0));
		// dieselbe Fahrt: bei intervals.icu, bei Strava und noch als intervals.icu-Zusatzfahrt gespeichert
		when(intervals.listActivities(any(), any(), any())).thenReturn(List.of());
		when(strava.historyRides(eq(1L), any(), any(), any(), any()))
				.thenReturn(Optional.of(List.of(ride("strava-1", day, 200))));
		ExtraRide stored = new ExtraRide(athlete, "i1");
		stored.setDate(day);
		stored.setTss(200);
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(stored));
		// … und als abgehaktes Workout mit der Strava-Fahrt
		PlannedWorkout linked = new PlannedWorkout(day, library.findById(5L).orElseThrow(), null, Phase.BASE);
		linked.setActivityId("strava-1");
		linked.setCompleted(true);
		when(plannedWorkouts.findByPlanAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(linked));

		service.refresh(athlete, 1L, Optional.of(CREDENTIALS), true, TODAY);

		// einmal 200 TSS, danach nur Abklingen: Fitness ≈ 200/42 × Abklingfaktor
		double once = FormService.advance(new FormService.LoadAnchor(day.minusDays(1), 0, 0), null,
				java.util.Map.of(day, 200), TARGET).fitness();
		assertThat(FormService.anchorOf(athlete).fitness()).isCloseTo(once, org.assertj.core.data.Offset.offset(0.01));
	}

	@Test
	void ridesFromADisconnectedSourceStillCount() {
		LocalDate day = WINDOW_START.minusDays(5);
		FormService.store(athlete, new FormService.LoadAnchor(day.minusDays(1), 0, 0));
		ExtraRide stored = new ExtraRide(athlete, "i1"); // intervals.icu inzwischen getrennt
		stored.setDate(day);
		stored.setTss(200);
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(stored));
		when(strava.historyRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.of(List.of()));

		service.refresh(athlete, 1L, Optional.empty(), true, TODAY);

		assertThat(FormService.anchorOf(athlete).fitness()).isGreaterThan(2);
	}

}
