package io.github.jakobfa.webtechproject.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.Sport;

class Festive500Test {

	private static LocalDate december(int day) {
		return LocalDate.of(2026, 12, day);
	}

	private static PlannedWorkout workout(int day, Double km) {
		PlannedWorkout workout = new PlannedWorkout();
		workout.setDate(december(day));
		workout.setActualDistanceKm(km);
		return workout;
	}

	private static ExtraRide extra(int day, Sport sport, Double km) {
		ExtraRide ride = new ExtraRide(null, "strava-" + day);
		ride.setDate(december(day));
		ride.setSport(sport);
		ride.setDistanceKm(km);
		return ride;
	}

	@Test
	void onlyRunsFromChristmasEveToNewYearsEve() {
		assertThat(Festive500.on(december(23), List.of(), List.of())).isEmpty();
		assertThat(Festive500.on(december(24), List.of(), List.of())).contains(new Festive500(0, 500));
		assertThat(Festive500.on(december(31), List.of(), List.of())).contains(new Festive500(0, 500));
		assertThat(Festive500.on(LocalDate.of(2027, 1, 1), List.of(), List.of())).isEmpty();
	}

	@Test
	void countsAllRidesInTheRangeButNoOtherSports() {
		var workouts = List.of(workout(23, 90.0), workout(24, 50.6), workout(25, null), workout(28, 70.0));
		var extras = List.of(extra(24, Sport.RIDE, 12.5), extra(25, Sport.RUN, 10.0), extra(26, null, 30.0));

		assertThat(Festive500.on(december(26), workouts, extras)).contains(new Festive500(93, 500));
	}

	@Test
	void roundsDownSoThatTheGoalIsNotReachedTooEarly() {
		assertThat(Festive500.on(december(31), List.of(workout(24, 499.9)), List.of()).orElseThrow().line())
				.isEqualTo("Festive 500: 499 von 500 km");
		assertThat(Festive500.on(december(31), List.of(workout(24, 499.9), workout(25, 0.1)), List.of())
				.orElseThrow().line()).isEqualTo("Festive 500: 500 von 500 km – geschafft!");
	}

}
