package io.github.jakobfa.webtechproject.integration.intervals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.model.Assessment;
import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.Sport;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;
import io.github.jakobfa.webtechproject.service.AthleteService;
import io.github.jakobfa.webtechproject.service.IntervalAccuracy;
import io.github.jakobfa.webtechproject.service.IntervalAccuracyService;
import io.github.jakobfa.webtechproject.service.PlanAdaptationService;
import io.github.jakobfa.webtechproject.service.WorkoutLibrary;

/**
 * Zuordnung gefahrener Einheiten zum Plan – mit gemockten Abhängigkeiten, ohne Datenbank und Netzwerk.
 */
class ActivityImportServiceTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 10, 21);
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-21T08:00:00Z"), ZoneOffset.UTC);
	private static final int FTP = 250;
	private static final IntervalsCredentials CREDENTIALS = new IntervalsCredentials("geheim", "i42");

	private final IntervalsConnectionService connectionService = mock(IntervalsConnectionService.class);
	private final IntervalsIcuClient client = mock(IntervalsIcuClient.class);
	private final AthleteService athleteService = mock(AthleteService.class);
	private final PlannedWorkoutRepository repository = mock(PlannedWorkoutRepository.class);
	private final ExtraRideRepository extraRides = mock(ExtraRideRepository.class);
	private final StravaService strava = mock(StravaService.class);
	private final WorkoutLibrary library = new WorkoutLibrary();
	private final IntervalAccuracyService intervalAccuracy = mock(IntervalAccuracyService.class);
	private final io.github.jakobfa.webtechproject.service.StravaDescriptionService descriptions = mock(
			io.github.jakobfa.webtechproject.service.StravaDescriptionService.class);
	private final ActivityImportService service = new ActivityImportService(connectionService, client,
			strava, athleteService, repository, extraRides, new PlanAdaptationService(library), library,
			intervalAccuracy, mock(io.github.jakobfa.webtechproject.service.TrainingPlanService.class), descriptions,
			CLOCK, new io.github.jakobfa.webtechproject.service.AiModeGuard(), mock(LoadAnchorService.class));

	@BeforeEach
	void connectedUserWithProfile() {
		Athlete athlete = new Athlete();
		athlete.setId(7L);
		athlete.setFtp(FTP);
		// Rollenfahrten mit Intervallen: im ERG-Modus genau getroffen
		when(intervalAccuracy.powerAccuracyOf(any(), any(), any(), eq(FTP))).thenReturn(Optional.of(
				new IntervalAccuracy.Result(IntervalAccuracy.Basis.POWER, 97, 3, List.of(), false, null)));
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.of(CREDENTIALS));
		when(athleteService.findByOwner(1L)).thenReturn(Optional.of(athlete));
	}

	private PlannedWorkout planned(LocalDate date) {
		return new PlannedWorkout(date, library.findById(5L).orElseThrow(), null, Phase.BASE);
	}

	/** Draußen, ohne Wattmesser: Last von intervals.icu */
	private static IntervalsActivity ride(String id, LocalDate date, int minutes, int load) {
		return new IntervalsActivity(id, date + "T17:00:00", "Ride", minutes * 60, minutes * 500.0, load, "WAHOO");
	}

	/** Auf der Rolle mit Wattmesser; die Normalized Power ist so gewählt, dass bei FTP 250 genau tss herauskommt */
	private static IntervalsActivity indoorRide(String id, LocalDate date, int minutes, int tss) {
		int normalizedPower = (int) Math.round(FTP * Math.sqrt(tss * 60.0 / (minutes * 100.0)));
		return new IntervalsActivity(id, date + "T17:00:00", "VirtualRide", minutes * 60, minutes * 500.0, tss,
				"WAHOO", true, normalizedPower, null, true);
	}

	private void givenPlan(PlannedWorkout... workouts) {
		when(repository.findByPlanAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(workouts));
	}

	@Test
	void ticksOffThePlannedWorkoutAndStoresActualValues() {
		PlannedWorkout yesterday = planned(TODAY.minusDays(1));
		yesterday.setRating(6);
		givenPlan(yesterday);
		when(client.listActivities(CREDENTIALS, TODAY.minusDays(ActivityImportService.DAYS_BACK), TODAY))
				.thenReturn(List.of(indoorRide("i1", TODAY.minusDays(1), 75, 70))); // geplant: 71 min, 67 TSS

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.matched()).isEqualTo(1);
		assertThat(yesterday.isCompleted()).isTrue();
		assertThat(yesterday.getActivityId()).isEqualTo("i1");
		assertThat(yesterday.getActualDurationMinutes()).isEqualTo(75);
		assertThat(yesterday.getActualDistanceKm()).isEqualTo(37.5);
		assertThat(yesterday.getActualTss()).isEqualTo(70);
		assertThat(yesterday.getRating()).as("Bewertung bleibt beim Nutzer").isEqualTo(6);
	}

	@Test
	void aRideFromThePlayerIsLinkedByItsStartAndConfirmedWithoutAsking() {
		PlannedWorkout today = planned(TODAY);
		today.setCompleted(true);
		today.setPlayerStartedAt(Instant.parse(TODAY + "T16:58:00Z")); // Fahrt startet 17:00 (Uhr in UTC)
		givenPlan(today);
		// passt nach Dauer gar nicht zum Workout (abgebrochen) und eine zweite, längere Fahrt am Abend
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(indoorRide("player", TODAY, 25, 20),
				new IntervalsActivity("abends", TODAY + "T19:30:00", "VirtualRide", 4800, 40000.0, 65, "WAHOO",
						true, 200, null, true)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.matched()).isEqualTo(1);
		assertThat(today.getActivityId()).isEqualTo("player");
		assertThat(today.getActivityConfirmed()).as("ohne Nachfrage").isTrue();
		assertThat(today.isCompleted()).isTrue();
		verify(descriptions).refresh(1L, today.getId());
	}

	@Test
	void aPlayerRideFarFromTheRecordedStartIsNotTaken() {
		PlannedWorkout today = planned(TODAY);
		today.setPlayerStartedAt(Instant.parse(TODAY + "T12:00:00Z"));
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(indoorRide("später", TODAY, 25, 20)));

		service.importRecent(1L);

		assertThat(today.getActivityConfirmed()).isNotEqualTo(Boolean.TRUE);
		verify(descriptions, never()).refresh(any(), any());
	}

	@Test
	void usesTheLongestRideOfTheDay() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				indoorRide("kurz", TODAY, 30, 20), indoorRide("lang", TODAY, 80, 65)));

		service.importRecent(1L);

		assertThat(today.getActivityId()).isEqualTo("lang");
	}

	@Test
	void runsCountAsExtraLoadButNeverTickOffARideWorkout() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				new IntervalsActivity("r1", TODAY + "T07:00:00", "Run", 1800, 5000.0, 30, "GARMIN"),
				new IntervalsActivity("s1", null, null, null, null, null, "STRAVA")));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.matched()).isZero();
		assertThat(today.isCompleted()).isFalse();
		assertThat(result.extra()).as("Lauf als Zusatzeinheit, Strava-Platzhalter nicht").isEqualTo(1);
		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides).save(saved.capture());
		assertThat(saved.getValue().getSport()).isEqualTo(Sport.RUN);
		assertThat(saved.getValue().getTss()).as("Trainingslast von intervals.icu").isEqualTo(30);
	}

	@Test
	void hardRunMakesTheNextHardRideSessionEasier() {
		PlannedWorkout tomorrow = planned(TODAY.plusDays(1)); // Sweet Spot 3 × 12
		givenPlan(tomorrow);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				new IntervalsActivity("r2", TODAY + "T07:00:00", "Run", 5400, 15000.0, 95, "GARMIN")));

		service.importRecent(1L);

		assertThat(tomorrow.getWorkoutId()).isEqualTo(1L); // ≥ 90 TSS → Ausrollen
		assertThat(tomorrow.getAdjustmentNote()).contains("95 TSS beim Laufen");
	}

	@Test
	void swimWithoutLoadIsEstimatedFromDuration() {
		givenPlan();
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				new IntervalsActivity("w1", TODAY + "T06:30:00", "Swim", 3600, 2500.0, null, "GARMIN")));

		service.importRecent(1L);

		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides).save(saved.capture());
		assertThat(saved.getValue().getSport()).isEqualTo(Sport.SWIM);
		assertThat(saved.getValue().getTss()).isEqualTo(45);
		assertThat(saved.getValue().isTssFromDuration()).isTrue();
	}

	@Test
	void daysWithoutRideStayOpen() {
		PlannedWorkout open = planned(TODAY.minusDays(2));
		givenPlan(open);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i1", TODAY.minusDays(1), 60, 40)));

		service.importRecent(1L);

		assertThat(open.isCompleted()).isFalse();
		assertThat(open.getActivityId()).isNull();
	}

	@Test
	void rideOnARestDayBecomesAnExtraRide() {
		givenPlan();
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i7", TODAY, 75, 40)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.extra()).isEqualTo(1);
		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides).save(saved.capture());
		assertThat(saved.getValue().getActivityId()).isEqualTo("i7");
		assertThat(saved.getValue().getDate()).isEqualTo(TODAY);
		assertThat(saved.getValue().getTss()).isEqualTo(40);
		assertThat(saved.getValue().assessment()).as("lockere Runde").isNull();
	}

	@Test
	void secondRideOnAPlannedDayIsAlsoAnExtraRide() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				indoorRide("kurz", TODAY, 30, 20), indoorRide("lang", TODAY, 80, 65)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).isEqualTo("lang");
		assertThat(result.extra()).isEqualTo(1);
	}

	@Test
	void hardExtraRideMakesTheNextHardSessionEasier() {
		PlannedWorkout tomorrow = planned(TODAY.plusDays(1)); // Sweet Spot 3 × 12
		givenPlan(tomorrow);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i8", TODAY, 150, 110)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.adjusted()).isEqualTo(1);
		assertThat(tomorrow.getWorkoutId()).isEqualTo(1L); // ≥ 90 TSS → Ausrollen
		assertThat(tomorrow.getAdjustmentNote()).contains("zusätzlich 110 TSS");
	}

	@Test
	void knownExtraRideIsUpdatedNotDuplicatedAndAdaptsOnlyOnce() {
		PlannedWorkout tomorrow = planned(TODAY.plusDays(1));
		givenPlan(tomorrow);
		ExtraRide known = new ExtraRide(new Athlete(), "i8");
		known.setDate(TODAY);
		known.setAdaptationApplied(true);
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(known));
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i8", TODAY, 150, 110)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.extra()).isZero();
		assertThat(known.assessment()).isEqualTo(Assessment.MUCH_HARDER);
		assertThat(tomorrow.getAdjustmentNote()).isNull();
		verify(extraRides).save(known);
	}

	@Test
	void quaelmichComputesTheLoadWithItsOwnFtpAndThreshold() {
		Athlete athlete = athleteService.findByOwner(1L).orElseThrow();
		athlete.setFtp(250);
		athlete.setMaxHeartRate(189); // Schwellenpuls ≈ 90 % = 170
		givenPlan();
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				// 1 h mit 200 W NP: IF 0,8 → 64 TSS – egal, was intervals.icu mit seiner FTP gerechnet hat
				new IntervalsActivity("i20", TODAY + "T09:00:00", "Ride", 3600, 30000.0, 99, "WAHOO", true, 200,
						150.0),
				// ohne Wattmesser: 1 h mit Ø 153 bpm → ((153−60)/(170−60))² × 100 ≈ 71
				new IntervalsActivity("i21", TODAY + "T17:00:00", "Ride", 3600, 25000.0, 40, "GARMIN", false, null,
						153.0)));

		service.importRecent(1L);

		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides, org.mockito.Mockito.times(2)).save(saved.capture());
		var byId = saved.getAllValues().stream()
				.collect(java.util.stream.Collectors.toMap(ExtraRide::getActivityId, r -> r));
		assertThat(byId.get("i20").getTss()).isEqualTo(64);
		assertThat(byId.get("i20").isTssFromHeartRate()).isFalse();
		assertThat(byId.get("i21").getTss()).isEqualTo(71);
		assertThat(byId.get("i21").isTssFromHeartRate()).isTrue();
	}

	@Test
	void loadWithoutPowerMeterIsMarkedAsEstimate() {
		givenPlan();
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(
				new IntervalsActivity("i10", TODAY + "T11:53:44", "GravelRide", 9213, 62695.0, 68, "OAUTH_CLIENT",
						false)));

		service.importRecent(1L);

		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides).save(saved.capture());
		assertThat(saved.getValue().getTss()).isEqualTo(68);
		assertThat(saved.getValue().isTssFromHeartRate()).isTrue();
	}

	@Test
	void rideStoredTwiceIsCleanedUp() {
		givenPlan();
		ExtraRide first = new ExtraRide(new Athlete(), "i9");
		ExtraRide second = new ExtraRide(new Athlete(), "i9");
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(first, second));
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i9", TODAY, 60, 40)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.extra()).isZero();
		verify(extraRides).deleteAll(List.of(second));
		verify(extraRides).save(first);
		verify(athleteService).lockForImport(7L);
	}

	@Test
	void extraRideDeletedInIntervalsIsRemoved() {
		givenPlan();
		ExtraRide gone = new ExtraRide(new Athlete(), "weg");
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(gone));
		when(client.listActivities(any(), any(), any())).thenReturn(List.of());

		service.importRecent(1L);

		verify(extraRides).deleteAll(List.of(gone));
	}

	private static RecordedActivity stravaRide(String id, LocalDate date, String time, int minutes, int tss) {
		return new RecordedActivity("strava-" + id, Sport.RIDE, java.time.LocalDateTime.parse(date + "T" + time),
				minutes * 60, minutes * 400.0, tss, true, false, false);
	}

	private static RecordedActivity indoorStravaRide(String id, LocalDate date, String time, int minutes, int tss) {
		return new RecordedActivity("strava-" + id, Sport.RIDE, java.time.LocalDateTime.parse(date + "T" + time),
				minutes * 60, minutes * 400.0, tss, false, false, false, 200, true);
	}

	private static RecordedActivity stravaRide(String id, LocalDate date, String time, int minutes) {
		return new RecordedActivity("strava-" + id, Sport.RIDE, java.time.LocalDateTime.parse(date + "T" + time),
				minutes * 60, minutes * 400.0, null, false, false, false);
	}

	private void givenStrava(RecordedActivity... rides) {
		when(strava.isConnected(1L)).thenReturn(true);
		when(strava.recentRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.of(List.of(rides)));
	}

	@Test
	void stravaOnlyUserGetsRidesToo() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		givenStrava(indoorStravaRide("5", TODAY, "07:30:00", 70, 65));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.matched()).isEqualTo(1);
		assertThat(today.getActivityId()).isEqualTo("strava-5");
		assertThat(today.getActualTss()).isEqualTo(65);
		verify(client, never()).listActivities(any(), any(), any());
	}

	@Test
	void sameRideFromBothSourcesCountsOnceAndStravaWins() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(indoorRide("i1", TODAY, 70, 65)));
		// Wahoo lädt auch zu Strava: Start 3 Minuten versetzt, gleiche Fahrt
		givenStrava(indoorStravaRide("6", TODAY, "17:03:00", 71, 66), stravaRide("7", TODAY, "07:10:00", 25));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.activities()).as("Pendelfahrt + Wahoo-Fahrt").isEqualTo(2);
		assertThat(today.getActivityId()).isEqualTo("strava-6");
		assertThat(result.extra()).isEqualTo(1);
	}

	@Test
	void laterStravaVersionReplacesTheLinkedIntervalsRide() {
		PlannedWorkout today = planned(TODAY);
		today.setActivityId("i1");
		today.setCompleted(true);
		today.setAdaptationApplied(true);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i1", TODAY, 70, 65)));
		givenStrava(stravaRide("6", TODAY, "17:03:00", 71, 66));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).as("Strava hat Vorrang, auch wenn intervals.icu schneller war")
				.isEqualTo("strava-6");
		assertThat(today.isAdaptationApplied()).as("keine doppelte Anpassung durch Quellwechsel").isTrue();
		assertThat(result.matched()).isZero();
		assertThat(result.extra()).isZero();
	}

	@Test
	void laterStravaVersionReplacesAKnownExtraRide() {
		givenPlan(planned(TODAY.plusDays(1)));
		ExtraRide known = new ExtraRide(new Athlete(), "i8");
		known.setDate(TODAY);
		known.setAdaptationApplied(true);
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(known));
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i8", TODAY, 150, 110)));
		givenStrava(stravaRide("9", TODAY, "17:02:00", 150));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(known.getActivityId()).isEqualTo("strava-9");
		assertThat(known.isAdaptationApplied()).isTrue();
		assertThat(result.extra()).isZero();
	}

	@Test
	void stravaOutageDoesNotDeleteStravaRides() {
		givenPlan();
		ExtraRide commute = new ExtraRide(new Athlete(), "strava-8");
		when(extraRides.findByAthleteIdAndDateBetween(eq(7L), any(), any())).thenReturn(List.of(commute));
		when(client.listActivities(any(), any(), any())).thenReturn(List.of());
		when(strava.isConnected(1L)).thenReturn(true);
		when(strava.recentRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.empty());

		service.importRecent(1L);

		verify(extraRides).deleteAll(List.of());
	}

	@Test
	void sameRideAgainUpdatesValuesButKeepsTheConfirmation() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		givenStrava(indoorStravaRide("5", TODAY, "07:30:00", 70, 65));
		service.importRecent(1L);
		today.setActivityConfirmed(true);

		// Schwellenpuls geändert → TSS neu geschätzt
		when(strava.recentRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.of(List.of(
				new RecordedActivity("strava-5", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:30:00"), 4200,
						28000.0, 58, true, false, false))));
		var result = service.importRecent(1L).orElseThrow();

		assertThat(result.matched()).isZero();
		assertThat(today.getActualTss()).isEqualTo(58);
		assertThat(today.isActualTssFromHeartRate()).isTrue();
		assertThat(today.getActivityConfirmed()).isTrue();
	}

	@Test
	void outdoorRideIsNeverTickedOffAutomaticallyEvenIfItFitsWell() {
		PlannedWorkout today = planned(TODAY); // 71 min, 67 TSS
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i4", TODAY, 72, 67)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).isNull();
		assertThat(today.isCompleted()).isFalse();
		assertThat(result.extra()).as("Zusatzfahrt – selbst zuordnen").isEqualTo(1);
	}

	@Test
	void indoorRideWithoutTheIntervalsIsNotTickedOff() {
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(indoorRide("i5", TODAY, 72, 67)));
		// gleiche Dauer und Last, aber z. B. gleichmäßig gefahren statt 3 × 12
		when(intervalAccuracy.powerAccuracyOf(any(), eq("i5"), any(), eq(FTP))).thenReturn(Optional.of(
				new IntervalAccuracy.Result(IntervalAccuracy.Basis.POWER, 70, 0, List.of(), true, null)));

		service.importRecent(1L);

		assertThat(today.getActivityId()).isNull();
	}

	@Test
	void indoorRulesAreStrict() {
		var sweetSpot = library.findById(5L).orElseThrow(); // 71 min
		int base = sweetSpot.getTss(); // geplante Last, mit Normalized Power gerechnet wie bei einer gefahrenen Fahrt
		java.util.function.BiFunction<Integer, Integer, RecordedActivity> indoor = (minutes,
				tss) -> new RecordedActivity("x", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:00:00"),
						minutes * 60, null, tss, false, false, false, 200, true);

		assertThat(ActivityImportService.fitsIndoorExactly(indoor.apply(71, base), sweetSpot)).isTrue();
		assertThat(ActivityImportService.fitsIndoorExactly(indoor.apply(63, base), sweetSpot)).as("zu kurz").isFalse();
		assertThat(ActivityImportService.fitsIndoorExactly(indoor.apply(82, base), sweetSpot)).as("zu lang").isFalse();
		assertThat(ActivityImportService.fitsIndoorExactly(indoor.apply(71, (int) Math.round(base * 0.83)), sweetSpot)).as("zu locker").isFalse();
		assertThat(ActivityImportService.fitsIndoorExactly(indoor.apply(71, (int) Math.round(base * 1.17)), sweetSpot)).as("zu hart").isFalse();
		assertThat(ActivityImportService.fitsIndoorExactly(new RecordedActivity("x", Sport.RIDE,
				java.time.LocalDateTime.parse(TODAY + "T07:00:00"), 71 * 60, null, base, true, false, false, null, true),
				sweetSpot)).as("nur Puls-TSS").isFalse();
	}

	@Test
	void earlierLooseMatchStaysUntilAnswered() {
		// nach den alten Regeln automatisch abgehakt (draußen) – darf nicht plötzlich wieder offen sein
		PlannedWorkout today = planned(TODAY);
		today.setActivityId("i6");
		today.setCompleted(true);
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i6", TODAY, 72, 67)));

		service.importRecent(1L);

		assertThat(today.getActivityId()).isEqualTo("i6");
		assertThat(today.isCompleted()).isTrue();
	}

	@Test
	void muchLongerRideIsNotThePlannedWorkout() {
		PlannedWorkout today = planned(TODAY); // 71 min
		givenPlan(today);
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i3", TODAY, 150, 90)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).as("150 statt 71 min").isNull();
		assertThat(result.extra()).isEqualTo(1);
	}

	@Test
	void hardWorkoutWithoutAnyLoadDataIsNeverTickedOffAutomatically() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		givenStrava(stravaRide("13", TODAY, "07:30:00", 71)); // passende Dauer, aber kein TSS

		service.importRecent(1L);

		assertThat(today.getActivityId()).isNull();
	}

	@Test
	void fitRulesAtTheBorders() {
		var sweetSpot = library.findById(5L).orElseThrow(); // 71 min
		int base = sweetSpot.getTss();
		java.util.function.BiFunction<Integer, Integer, RecordedActivity> ride = (minutes, tss) -> new RecordedActivity(
				"x", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:00:00"), minutes * 60, null, tss, false,
				false, false);

		assertThat(ActivityImportService.fitsWorkout(ride.apply(57, base), sweetSpot)).isTrue();
		assertThat(ActivityImportService.fitsWorkout(ride.apply(56, base), sweetSpot)).isFalse();
		assertThat(ActivityImportService.fitsWorkout(ride.apply(92, base), sweetSpot)).isTrue();
		assertThat(ActivityImportService.fitsWorkout(ride.apply(93, base), sweetSpot)).isFalse();
		assertThat(ActivityImportService.fitsWorkout(ride.apply(71, (int) Math.round(base * 0.74)), sweetSpot)).isFalse();
		assertThat(ActivityImportService.fitsWorkout(ride.apply(71, (int) Math.round(base * 1.36)), sweetSpot)).isFalse();

		var endurance = WorkoutLibrary.endurance(90);
		assertThat(ActivityImportService.fitsWorkout(ride.apply(90, null), endurance))
				.as("lockere Fahrt ohne TSS: Dauer reicht").isTrue();
	}

	@Test
	void commuteNeverTicksOffAWorkout() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		givenPlan(today);
		givenStrava(new RecordedActivity("strava-9", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:30:00"),
				3600, 20000.0, 55, false, false, true));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).isNull();
		assertThat(result.extra()).isEqualTo(1);
	}

	@Test
	void easyRideDoesNotCountAsAHardWorkout() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY); // Sweet Spot 3 × 12, 71 min
		givenPlan(today);
		// lang genug, aber viel zu locker (≈25 statt ≈70 TSS)
		givenStrava(new RecordedActivity("strava-10", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:30:00"),
				3300, 20000.0, 25, false, false, false));

		service.importRecent(1L);

		assertThat(today.getActivityId()).isNull();
		assertThat(today.isCompleted()).isFalse();
	}

	@Test
	void earlierAutomaticMatchThatNoLongerFitsIsReleased() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		today.setActivityId("strava-11");
		today.setCompleted(true);
		today.setActualTss(25);
		givenPlan(today);
		givenStrava(new RecordedActivity("strava-11", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:30:00"),
				3300, 20000.0, 25, false, false, false));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).isNull();
		assertThat(today.isCompleted()).isFalse();
		assertThat(result.extra()).as("wird zur Zusatzfahrt").isEqualTo(1);
	}

	@Test
	void confirmedMatchStaysEvenIfItDoesNotFit() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		today.setActivityId("strava-12");
		today.setCompleted(true);
		today.setActivityConfirmed(true);
		givenPlan(today);
		givenStrava(new RecordedActivity("strava-12", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:30:00"),
				1800, 10000.0, 20, false, false, true));

		service.importRecent(1L);

		assertThat(today.getActivityId()).isEqualTo("strava-12");
		assertThat(today.isCompleted()).isTrue();
	}

	@Test
	void wednesdayCaseBothCommutesShowUpAsExtraRides() {
		// FTP-Test (65 min, 64 TSS) war früher automatisch mit der 55-min-Pendelfahrt verknüpft
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout ftpTest = new PlannedWorkout(TODAY, library.findById(11L).orElseThrow(), null, Phase.BASE);
		ftpTest.setActivityId("strava-55");
		ftpTest.setCompleted(true);
		givenPlan(ftpTest);
		givenStrava(
				new RecordedActivity("strava-55", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T17:10:00"), 3300,
						22400.0, 25, true, false, false),
				new RecordedActivity("strava-36", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T07:40:00"), 2160,
						14200.0, 34, true, false, false));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(ftpTest.getActivityId()).isNull();
		assertThat(ftpTest.isCompleted()).isFalse();
		var saved = org.mockito.ArgumentCaptor.forClass(ExtraRide.class);
		verify(extraRides, org.mockito.Mockito.times(2)).save(saved.capture());
		assertThat(saved.getAllValues()).extracting(ExtraRide::getActivityId)
				.containsExactlyInAnyOrder("strava-55", "strava-36");
		assertThat(result.extra()).isEqualTo(2);
	}

	@Test
	void rejectedRideIsNeverMatchedAgain() {
		PlannedWorkout today = planned(TODAY);
		today.setRejectedActivityId("i5");
		givenPlan(today);
		// würde perfekt passen – aber der Nutzer hat gesagt: anderes Training
		when(client.listActivities(any(), any(), any())).thenReturn(List.of(ride("i5", TODAY, 71, 67)));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(today.getActivityId()).isNull();
		assertThat(result.extra()).isEqualTo(1);
	}

	@Test
	void oldNoAnswerIsConvertedIntoARejection() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout ftpTest = new PlannedWorkout(TODAY, library.findById(11L).orElseThrow(), null, Phase.BASE);
		ftpTest.setActivityId("strava-55");
		ftpTest.setActivityConfirmed(false); // so hat "Nein, anderes Training" früher gespeichert
		givenPlan(ftpTest);
		givenStrava(new RecordedActivity("strava-55", Sport.RIDE, java.time.LocalDateTime.parse(TODAY + "T17:10:00"),
				3300, 22400.0, 25, true, false, false));

		var result = service.importRecent(1L).orElseThrow();

		assertThat(ftpTest.getActivityId()).isNull();
		assertThat(ftpTest.getRejectedActivityId()).isEqualTo("strava-55");
		assertThat(result.extra()).as("die Pendelfahrt steht jetzt sichtbar am Tag").isEqualTo(1);
	}

	@Test
	void rejectedRideStaysLinkedWhileStravaIsDown() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());
		PlannedWorkout today = planned(TODAY);
		today.setActivityId("strava-55");
		today.setActivityConfirmed(false);
		givenPlan(today);
		when(strava.isConnected(1L)).thenReturn(true);
		when(strava.recentRides(eq(1L), any(), any(), any(), any())).thenReturn(Optional.empty());

		service.importRecent(1L);

		assertThat(today.getActivityId()).as("erst lösen, wenn Strava wieder antwortet").isEqualTo("strava-55");
	}

	@Test
	void doesNothingWithoutConnection() {
		when(connectionService.credentialsOf(1L)).thenReturn(Optional.empty());

		assertThat(service.importRecent(1L)).isEmpty();
		verify(client, never()).listActivities(any(), any(), any());
	}

}
