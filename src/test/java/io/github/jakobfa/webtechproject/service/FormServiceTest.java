package io.github.jakobfa.webtechproject.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.Phase;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.SkipReason;

class FormServiceTest {

	private static final LocalDate TODAY = LocalDate.of(2026, 10, 24);
	private final WorkoutLibrary library = new WorkoutLibrary();
	private final FormService service = new FormService(null, null, null, library, null);

	/** Sweet Spot 3 × 12 = 67 TSS */
	private PlannedWorkout sweetSpot(LocalDate date) {
		return new PlannedWorkout(date, library.findById(5L).orElseThrow(), null, Phase.BASE);
	}

	@Test
	void fitnessBuildsSlowlyFatigueQuickly() {
		List<PlannedWorkout> done = new ArrayList<>();
		for (int i = 20; i >= 1; i--) {
			PlannedWorkout workout = sweetSpot(TODAY.minusDays(i));
			workout.setCompleted(true);
			done.add(workout);
		}

		var curve = service.curve(done, List.of(), TODAY, TODAY.plusDays(10));

		FormService.Day yesterday = curve.days().get(curve.days().size() - 12);
		assertThat(yesterday.fatigue()).isGreaterThan(yesterday.fitness());
		assertThat(yesterday.form()).isNegative(); // täglich hart trainiert → müde
		assertThat(curve.eventForm()).as("10 Tage Ruhe → frisch").isPositive();
	}

	@Test
	void pastCountsWhatWasRiddenFutureWhatIsPlanned() {
		PlannedWorkout ridden = sweetSpot(TODAY.minusDays(2));
		ridden.setActualTss(120);
		PlannedWorkout missed = sweetSpot(TODAY.minusDays(1)); // nicht gefahren → 0
		PlannedWorkout skippedTomorrow = sweetSpot(TODAY.plusDays(1));
		skippedTomorrow.setSkipReason(SkipReason.PAUSE);
		PlannedWorkout planned = sweetSpot(TODAY.plusDays(2));
		ExtraRide commute = new ExtraRide(new Athlete(), "x");
		commute.setDate(TODAY.minusDays(1));
		commute.setTss(30);

		var curve = service.curve(List.of(ridden, missed, skippedTomorrow, planned), List.of(commute), TODAY,
				TODAY.plusDays(3));

		assertThat(curve.days()).extracting(FormService.Day::tss).containsExactly(120, 30, 0, 0, 73, 0);
		assertThat(curve.days()).extracting(FormService.Day::planned)
				.containsExactly(false, false, false, true, true, true);
		assertThat(curve.today().date()).isEqualTo(TODAY);
	}

	@Test
	void aRideWithoutTssCountsWithAnEstimateFromItsDuration() {
		PlannedWorkout ridden = sweetSpot(TODAY.minusDays(1));
		ridden.setActivityId("strava-1");
		ridden.setActualDurationMinutes(60);

		var curve = service.curve(List.of(ridden), List.of(), TODAY, TODAY);

		assertThat(curve.days().get(0).tss()).isEqualTo(ProgressService.estimate(60)).isPositive();
	}


	@Test
	void withAnAnchorTheCurveStartsFromItInsteadOfZero() {
		PlannedWorkout ridden = sweetSpot(TODAY.minusDays(1));
		ridden.setActualTss(60);
		PlannedWorkout beforeAnchor = sweetSpot(TODAY.minusDays(20));
		beforeAnchor.setActualTss(500); // steckt schon im Startwert, darf nicht noch einmal zählen
		var anchor = new FormService.LoadAnchor(TODAY.minusDays(10), 50, 70);

		var curve = service.curve(List.of(beforeAnchor, ridden), List.of(), TODAY, TODAY, anchor);

		assertThat(curve.days().getFirst().date()).isEqualTo(TODAY.minusDays(9));
		assertThat(curve.days().getFirst().form()).isEqualTo(-20.0); // 50 − 70 vom Startwert
		assertThat(curve.today().fitness()).as("Fitness fällt langsam von 50").isBetween(38.0, 50.0);
		assertThat(curve.today().fatigue()).as("Ermüdung fällt schnell").isLessThan(30.0);
	}

	@Test
	void advanceMatchesTheCurve() {
		List<PlannedWorkout> done = new ArrayList<>();
		for (int i = 30; i >= 1; i -= 2) {
			PlannedWorkout workout = sweetSpot(TODAY.minusDays(i));
			workout.setActualTss(80);
			done.add(workout);
		}
		var anchor = new FormService.LoadAnchor(TODAY.minusDays(40), 30, 40);

		var curve = service.curve(done, List.of(), TODAY, TODAY, anchor);
		var advanced = FormService.advance(anchor, null, service.actualLoad(done, List.of()), TODAY.minusDays(1));

		FormService.Day yesterday = curve.days().get(curve.days().size() - 2);
		assertThat(advanced.fitness()).isCloseTo(yesterday.fitness(), org.assertj.core.data.Offset.offset(0.1));
		assertThat(advanced.fatigue()).isCloseTo(yesterday.fatigue(), org.assertj.core.data.Offset.offset(0.1));
	}

	@Test
	void anAnchorInTheFutureIsIgnored() {
		PlannedWorkout ridden = sweetSpot(TODAY.minusDays(1));
		ridden.setActualTss(60);

		var curve = service.curve(List.of(ridden), List.of(), TODAY, TODAY,
				new FormService.LoadAnchor(TODAY.plusDays(3), 50, 50));

		assertThat(curve.days().getFirst().date()).isEqualTo(TODAY.minusDays(1));
		assertThat(curve.days().getFirst().fitness()).isLessThan(5);
	}

}
