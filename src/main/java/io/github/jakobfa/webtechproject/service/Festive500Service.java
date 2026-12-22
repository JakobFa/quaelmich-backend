package io.github.jakobfa.webtechproject.service;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;

import io.github.jakobfa.webtechproject.repository.ExtraRideRepository;
import io.github.jakobfa.webtechproject.repository.PlannedWorkoutRepository;

/** Stand der Festive 500 am Tag einer Fahrt, für die Strava-Beschreibung und das Story-Overlay */
@Service
public class Festive500Service {

	private final AthleteService athleteService;
	private final PlannedWorkoutRepository plannedWorkouts;
	private final ExtraRideRepository extraRides;

	public Festive500Service(AthleteService athleteService, PlannedWorkoutRepository plannedWorkouts,
			ExtraRideRepository extraRides) {
		this.athleteService = athleteService;
		this.plannedWorkouts = plannedWorkouts;
		this.extraRides = extraRides;
	}

	/** Stand am Ende dieses Tages; leer außerhalb vom 24. bis 31. Dezember oder ohne Profil */
	public Optional<Festive500> on(LocalDate day, Long userId) {
		return Festive500.startFor(day).flatMap(start -> athleteService.findByOwner(userId)
				.flatMap(athlete -> Festive500.on(day,
						plannedWorkouts.findByPlanAthleteIdAndDateBetween(athlete.getId(), start, day),
						extraRides.findByAthleteIdAndDateBetween(athlete.getId(), start, day))));
	}

}
