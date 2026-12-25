package io.github.jakobfa.webtechproject.service;

import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.jakobfa.webtechproject.integration.RecordedActivity;
import io.github.jakobfa.webtechproject.integration.strava.StravaService;
import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.Workout;

/**
 * Schreibt das geplante Training in die Beschreibung der Strava-Fahrt – aber nur, wenn der Nutzer es
 * eingeschaltet hat und bestätigt ist, dass die Fahrt das Training war. Pendel- und Zusatzfahrten bleiben,
 * wie sie sind. Läuft im Hintergrund, damit Abhaken und Bewerten nicht auf Strava warten.
 */
@Service
public class StravaDescriptionService {

	private final PlannedWorkoutService plannedWorkoutService;
	private final WorkoutLibrary library;
	private final StravaService strava;
	private final IntervalAccuracyService intervalAccuracy;
	private final Festive500Service festive500;

	/** Eine Fahrt nicht gleichzeitig zweimal bearbeiten (schnelles Klicken bei der Bewertung) */
	private final ConcurrentHashMap<Long, Object> locks = new ConcurrentHashMap<>();

	public StravaDescriptionService(PlannedWorkoutService plannedWorkoutService, WorkoutLibrary library,
			StravaService strava, IntervalAccuracyService intervalAccuracy, Festive500Service festive500) {
		this.plannedWorkoutService = plannedWorkoutService;
		this.library = library;
		this.strava = strava;
		this.intervalAccuracy = intervalAccuracy;
		this.festive500 = festive500;
	}

	/** Nach Bestätigen, Zuordnen, Abhaken oder Bewerten: Block schreiben, aktualisieren oder entfernen */
	@Async
	@Transactional
	public void refresh(Long userId, Long plannedId) {
		if (!strava.writesDescriptions(userId)) {
			return;
		}
		plannedWorkoutService.findOwned(plannedId, userId)
				.filter(planned -> RecordedActivity.isFromStrava(planned.getActivityId()))
				.ifPresent(planned -> {
					long activityId = stravaId(planned.getActivityId());
					boolean confirmed = isConfirmedTraining(planned);
					RampTest.Result rampTest = confirmed ? rampTestOf(planned, userId) : null;
					String block = confirmed ? blockFor(planned, userId, rampTest) : null;
					String training = confirmed ? library.resolve(planned.getWorkoutId(), planned.getDurationMinutes())
							.map(Workout::getTitle)
							.map(name -> rampTest == null ? name : StravaDescription.rampTestTitle(name, rampTest))
							.orElse(null) : null;
					// während der Festive 500 heißt die Fahrt danach, egal wie gut sie zum Plan passt
					String festive = confirmed
							? festive500.on(planned.getDate(), userId).map(Festive500::line).orElse(null)
							: null;
					if (festive != null) {
						// trägt die Fahrt schon den Namen des Trainings oder einen älteren Stand, war das quaelmich
						edit(userId, activityId, block, festive,
								name -> name.equals(training) || Festive500.isLine(name));
					} else {
						edit(userId, activityId, block, training, name -> false);
					}
				});
	}

	/** Die Fahrt war doch nicht das Training ("Nein") – Block wieder entfernen */
	@Async
	@Transactional
	public void remove(Long userId, String activityId) {
		if (RecordedActivity.isFromStrava(activityId) && strava.writesDescriptions(userId)) {
			edit(userId, stravaId(activityId), null, null, name -> false);
		}
	}

	/**
	 * title: neuer Titel (nur bei Standardnamen und Titeln, die replaceable als eigene erkennt), null = Titel
	 * nicht anfassen
	 */
	private void edit(Long userId, long activityId, String block, String title, Predicate<String> replaceable) {
		synchronized (locks.computeIfAbsent(activityId, id -> new Object())) {
			strava.editActivity(userId, activityId, (description, commute) -> {
				if (commute && block != null) {
					return null; // Pendelfahrt: nichts reinschreiben
				}
				return StravaDescription.merge(description, block);
			}, title, replaceable);
		}
	}

	static boolean isConfirmedTraining(PlannedWorkout planned) {
		return planned.isCompleted() && Boolean.TRUE.equals(planned.getActivityConfirmed());
	}

	/** Beim FTP-Test: das Ergebnis aus den Sekundenwerten der Fahrt (leer, wenn keine Rampe erkennbar ist) */
	private RampTest.Result rampTestOf(PlannedWorkout planned, Long userId) {
		boolean ftpTest = library.resolve(planned.getWorkoutId(), planned.getDurationMinutes())
				.map(workout -> workout.getType() == io.github.jakobfa.webtechproject.model.WorkoutType.FTP_TEST)
				.orElse(false);
		return ftpTest ? intervalAccuracy.rampTestOf(planned.getActivityId(), userId).orElse(null) : null;
	}

	private String blockFor(PlannedWorkout planned, Long userId, RampTest.Result rampTest) {
		Workout workout = library.resolve(planned.getWorkoutId(), planned.getDurationMinutes()).orElseThrow();
		Athlete athlete = planned.getPlan().getAthlete();
		int week = (int) (ChronoUnit.DAYS.between(planned.getPlan().getStartDate(), planned.getDate()) / 7) + 1;
		var accuracy = intervalAccuracy.accuracy(planned.getId(), userId);
		return StravaDescription.block(new StravaDescription.Content(workout, planned.getPhase(), Math.max(week, 1),
				athlete.isHeartRateMode(), planned.getActualDurationMinutes(), planned.getActualTss(),
				accuracy.map(IntervalAccuracy.Result::score).orElse(null),
				accuracy.map(IntervalAccuracy.Result::uncertain).orElse(false), planned.getRating(), rampTest,
				festive500.on(planned.getDate(), userId).orElse(null)));
	}

	private static long stravaId(String activityId) {
		return Long.parseLong(activityId.substring(RecordedActivity.STRAVA_PREFIX.length()));
	}

}
