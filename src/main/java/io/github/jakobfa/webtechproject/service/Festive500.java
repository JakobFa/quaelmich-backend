package io.github.jakobfa.webtechproject.service;

import java.time.LocalDate;
import java.time.Month;
import java.util.Collection;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

import io.github.jakobfa.webtechproject.model.ExtraRide;
import io.github.jakobfa.webtechproject.model.PlannedWorkout;
import io.github.jakobfa.webtechproject.model.Sport;

/**
 * Stand bei der Festive 500: 500 km auf dem Rad vom 24. bis 31. Dezember. Es zählen alle Radfahrten, draußen und
 * auf der Rolle, auch Pendel- und Zusatzfahrten.
 *
 * @param riddenKm volle Kilometer, abgerundet – 499,9 km sind noch nicht geschafft
 */
public record Festive500(int riddenKm, int goalKm) {

	static final int GOAL_KM = 500;
	private static final int FIRST_DAY = 24;
	private static final Pattern LINE = Pattern.compile("Festive 500: \\d+ von \\d+ km(?: – geschafft!)?");

	/** Erster Tag der Festive 500, zu der dieser Tag gehört; leer außerhalb des Zeitraums */
	static Optional<LocalDate> startFor(LocalDate day) {
		return day.getMonth() == Month.DECEMBER && day.getDayOfMonth() >= FIRST_DAY
				? Optional.of(day.withDayOfMonth(FIRST_DAY))
				: Optional.empty();
	}

	/** Stand am Ende dieses Tages; leer, wenn der Tag nicht zur Festive 500 gehört */
	static Optional<Festive500> on(LocalDate day, Collection<PlannedWorkout> workouts, Collection<ExtraRide> extras) {
		return startFor(day).map(start -> {
			Stream<Double> planned = workouts.stream().filter(workout -> inRange(workout.getDate(), start, day))
					.map(PlannedWorkout::getActualDistanceKm);
			Stream<Double> extra = extras.stream().filter(ride -> ride.getSport() == Sport.RIDE)
					.filter(ride -> inRange(ride.getDate(), start, day)).map(ExtraRide::getDistanceKm);
			// Rollenfahrten ohne Distanz haben keinen Wert
			DoubleStream distances = Stream.concat(planned, extra).filter(km -> km != null)
					.mapToDouble(Double::doubleValue);
			// in Zehntelkilometern zählen, sonst würde z. B. 499,9999… statt 500 abgerundet
			long tenths = distances.mapToLong(km -> Math.round(km * 10)).sum();
			return new Festive500((int) (tenths / 10), GOAL_KM);
		});
	}

	private static boolean inRange(LocalDate date, LocalDate from, LocalDate to) {
		return !date.isBefore(from) && !date.isAfter(to);
	}

	/** Titel der Strava-Fahrt und oberste Zeile der Beschreibung, z. B. "Festive 500: 187 von 500 km" */
	String line() {
		return "Festive 500: " + riddenKm + " von " + goalKm + " km" + (riddenKm >= goalKm ? " – geschafft!" : "");
	}

	/** Ist das ein von quaelmich gesetzter Titel (auch mit einem älteren Stand)? */
	static boolean isLine(String text) {
		return text != null && LINE.matcher(text).matches();
	}

}
