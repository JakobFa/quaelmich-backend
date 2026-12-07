package io.github.jakobfa.webtechproject.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.jakobfa.webtechproject.model.Athlete;
import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.SkipReason;
import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.TrainingPlanRepository;

/**
 * Fitness, Ermüdung und Form aus der Belastung (TSS) – das übliche Modell aus TrainingPeaks & Co.:
 * Fitness = gleitender Schnitt über 42 Tage, Ermüdung über 7 Tage, Form = Fitness − Ermüdung des Vortags.
 * Bis heute zählt, was gefahren wurde; ab morgen (und heute, solange nichts gefahren ist) das Geplante –
 * so sieht man, mit welcher Form man voraussichtlich zum Event kommt.
 * Gestartet wird beim gespeicherten Startwert ({@link LoadAnchor}), sonst bei null mit den ältesten Daten.
 */
@Service
public class FormService {

	static final int FITNESS_DAYS = 42;
	static final int FATIGUE_DAYS = 7;

	/** Ein Tag der Kurve; planned = Zukunft, nur aus dem Plan berechnet */
	public record Day(LocalDate date, int tss, double fitness, double fatigue, double form, boolean planned) {
	}

	/** eventForm = voraussichtliche Form am Eventtag (null, wenn das Event schon vorbei ist) */
	public record FormCurve(List<Day> days, Day today, Double eventForm, LocalDate eventDate) {
	}

	/** Fitness und Ermüdung am Ende des Tages date – Startwert der Kurve */
	public record LoadAnchor(LocalDate date, double fitness, double fatigue) {
	}

	/** Gespeicherter Startwert des Athleten, null ohne */
	public static LoadAnchor anchorOf(Athlete athlete) {
		if (athlete.getLoadAnchorDate() == null || athlete.getLoadAnchorFitness() == null
				|| athlete.getLoadAnchorFatigue() == null) {
			return null;
		}
		return new LoadAnchor(athlete.getLoadAnchorDate(), athlete.getLoadAnchorFitness(),
				athlete.getLoadAnchorFatigue());
	}

	public static void store(Athlete athlete, LoadAnchor anchor) {
		athlete.setLoadAnchorDate(anchor.date());
		athlete.setLoadAnchorFitness(anchor.fitness());
		athlete.setLoadAnchorFatigue(anchor.fatigue());
	}

	/**
	 * Rechnet Fitness und Ermüdung vom Startwert bis zum Ende von to weiter (ohne Startwert: ab null am Tag vor
	 * from). Tage ohne Eintrag in daily zählen mit 0 TSS.
	 */
	public static LoadAnchor advance(LoadAnchor start, LocalDate from, Map<LocalDate, Integer> daily, LocalDate to) {
		double fitness = start == null ? 0 : start.fitness();
		double fatigue = start == null ? 0 : start.fatigue();
		LocalDate first = start == null ? from : start.date().plusDays(1);
		for (LocalDate date = first; !date.isAfter(to); date = date.plusDays(1)) {
			int tss = daily.getOrDefault(date, 0);
			fitness += (tss - fitness) / FITNESS_DAYS;
			fatigue += (tss - fatigue) / FATIGUE_DAYS;
		}
		return new LoadAnchor(to, fitness, fatigue);
	}

	private final AthleteService athleteService;
	private final TrainingPlanRepository plans;
	private final ExtraRideRepository extraRides;
	private final WorkoutLibrary library;
	private final Clock clock;

	public FormService(AthleteService athleteService, TrainingPlanRepository plans, ExtraRideRepository extraRides,
			WorkoutLibrary library, Clock clock) {
		this.athleteService = athleteService;
		this.plans = plans;
		this.extraRides = extraRides;
		this.library = library;
		this.clock = clock;
	}

	/** Leer ohne Profil oder Plan */
	@Transactional(readOnly = true)
	public Optional<FormCurve> curveOf(Long userId) {
		return athleteService.findByOwner(userId).flatMap(athlete -> plans.findByAthleteId(athlete.getId())
				.map(plan -> curve(plan.getWorkouts(), extraRides.findByAthleteId(athlete.getId()),
						LocalDate.now(clock), athlete.hasEventGoal() ? athlete.getEvent().getDate()
								: LocalDate.now(clock).plusWeeks(PlanGenerator.OPEN_HORIZON_WEEKS),
						anchorOf(athlete))));
	}

	/**
	 * Gemachte Belastung je Tag: Fahrten mit TSS (oder aus der Dauer geschätzt), abgehakte Workouts ohne Fahrt
	 * mit ihrem geplanten TSS und alle Zusatzeinheiten
	 */
	public Map<LocalDate, Integer> actualLoad(List<PlannedWorkout> workouts, List<ExtraRide> rides) {
		Map<LocalDate, Integer> actual = new TreeMap<>();
		for (PlannedWorkout workout : workouts) {
			Integer done = doneTss(workout);
			if (done != null) {
				actual.merge(workout.getDate(), done, Integer::sum);
			}
		}
		for (ExtraRide ride : rides) {
			actual.merge(ride.getDate(), ProgressService.xpOf(ride), Integer::sum);
		}
		return actual;
	}

	/** Belastung eines gemachten Workouts, null wenn (noch) nicht gemacht */
	private Integer doneTss(PlannedWorkout workout) {
		if (workout.getActualTss() != null) {
			return workout.getActualTss();
		}
		if (workout.getActivityId() != null && workout.getActualDurationMinutes() != null) {
			// gefahren, aber ohne TSS (z. B. ohne Watt und Puls): wie bei den Erfahrungspunkten aus der Dauer schätzen
			return ProgressService.estimate(workout.getActualDurationMinutes());
		}
		return workout.isCompleted() ? plannedTss(workout) : null;
	}

	private int plannedTss(PlannedWorkout workout) {
		return library.resolve(workout.getWorkoutId(), workout.getDurationMinutes()).map(w -> w.getTss()).orElse(0);
	}

	FormCurve curve(List<PlannedWorkout> workouts, List<ExtraRide> rides, LocalDate today, LocalDate eventDate) {
		return curve(workouts, rides, today, eventDate, null);
	}

	FormCurve curve(List<PlannedWorkout> workouts, List<ExtraRide> rides, LocalDate today, LocalDate eventDate,
			LoadAnchor anchor) {
		Map<LocalDate, Integer> actual = actualLoad(workouts, rides);
		Map<LocalDate, Integer> planned = new TreeMap<>();
		for (PlannedWorkout workout : workouts) {
			if (doneTss(workout) == null && !workout.getDate().isBefore(today) && workout.getSkipReason() == null) {
				planned.merge(workout.getDate(), plannedTss(workout), Integer::sum);
			}
		}

		// mit Startwert ab dem Tag danach (was davor war, steckt im Startwert), sonst ab den ältesten Daten
		boolean anchored = anchor != null && anchor.date().isBefore(today);
		LocalDate start = anchored ? anchor.date().plusDays(1)
				: java.util.stream.Stream.concat(actual.keySet().stream(), planned.keySet().stream())
						.min(LocalDate::compareTo).orElse(today);
		LocalDate end = eventDate.isAfter(today) ? eventDate : today;

		List<Day> days = new ArrayList<>();
		double fitness = anchored ? anchor.fitness() : 0;
		double fatigue = anchored ? anchor.fatigue() : 0;
		Day todayDay = null;
		Double eventForm = null;
		for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
			double form = fitness - fatigue; // Form des Tages = Stand vom Vortag
			boolean future = date.isAfter(today) || (date.equals(today) && !actual.containsKey(today));
			int tss = actual.getOrDefault(date, 0) + (future ? planned.getOrDefault(date, 0) : 0);
			fitness += (tss - fitness) / FITNESS_DAYS;
			fatigue += (tss - fatigue) / FATIGUE_DAYS;
			Day day = new Day(date, tss, round(fitness), round(fatigue), round(form), future && !date.equals(today));
			days.add(day);
			if (date.equals(today)) {
				todayDay = day;
			}
			if (date.equals(eventDate)) {
				eventForm = round(form);
			}
		}
		return new FormCurve(days, todayDay, eventDate.isBefore(today) ? null : eventForm, eventDate);
	}

	private static double round(double value) {
		return Math.round(value * 10) / 10.0;
	}

}
