package io.github.jakobfa.webtechproject.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.garmin.fit.Decode;
import com.garmin.fit.File;
import com.garmin.fit.FileIdMesg;
import com.garmin.fit.FileIdMesgListener;
import com.garmin.fit.Intensity;
import com.garmin.fit.MesgBroadcaster;
import com.garmin.fit.Sport;
import com.garmin.fit.WktStepDuration;
import com.garmin.fit.WktStepTarget;
import com.garmin.fit.WorkoutMesg;
import com.garmin.fit.WorkoutMesgListener;
import com.garmin.fit.WorkoutStepMesg;
import com.garmin.fit.WorkoutStepMesgListener;

import io.github.jakobfa.webtechproject.model.HeartRateTargets;
import io.github.jakobfa.webtechproject.model.Workout;

/**
 * Exportiert Workouts und liest die Datei mit dem Garmin-Decoder wieder ein – so wie ein Radcomputer.
 */
class FitWorkoutExporterTest {

	private final FitWorkoutExporter exporter = new FitWorkoutExporter(
			Clock.fixed(Instant.parse("2026-10-20T10:00:00Z"), ZoneOffset.UTC));
	private final WorkoutLibrary library = new WorkoutLibrary();

	private record Decoded(List<FileIdMesg> fileIds, List<WorkoutMesg> workouts, List<WorkoutStepMesg> steps) {
	}

	private static Decoded decode(byte[] bytes) {
		Decoded decoded = new Decoded(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
		Decode decode = new Decode();
		MesgBroadcaster broadcaster = new MesgBroadcaster(decode);
		broadcaster.addListener((FileIdMesgListener) decoded.fileIds()::add);
		broadcaster.addListener((WorkoutMesgListener) decoded.workouts()::add);
		broadcaster.addListener((WorkoutStepMesgListener) decoded.steps()::add);
		decode.read(new ByteArrayInputStream(bytes), broadcaster, broadcaster);
		return decoded;
	}

	@Test
	void producesAValidFitFile() {
		byte[] bytes = exporter.export(library.findById(5L).orElseThrow());

		assertThat(new Decode().checkFileIntegrity(new ByteArrayInputStream(bytes))).isTrue();
	}

	@Test
	void containsWorkoutWithNameSportAndAllSteps() {
		Workout sweetSpot = library.findById(5L).orElseThrow();

		Decoded decoded = decode(exporter.export(sweetSpot));

		assertThat(decoded.fileIds()).singleElement()
				.satisfies(fileId -> assertThat(fileId.getType()).isEqualTo(File.WORKOUT));
		int steps = FitWorkoutExporter.withoutRamps(sweetSpot.getSteps()).size();
		assertThat(decoded.workouts()).singleElement().satisfies(workout -> {
			assertThat(workout.getWktName()).isEqualTo("Sweet Spot 3 × 12");
			assertThat(workout.getSport()).isEqualTo(Sport.CYCLING);
			assertThat(workout.getNumValidSteps()).isEqualTo(steps);
		});
		assertThat(decoded.steps()).hasSize(steps);
	}

	/** Eigene Workouts dürfen 500 Zeichen Beschreibung haben, eine .fit-Datei nur 254 Byte je Text */
	@Test
	void shortensTextsThatAreTooLongForFit() {
		Workout original = library.findById(5L).orElseThrow();
		Workout workout = spy(original);
		doReturn("🚴".repeat(80)).when(workout).getTitle();
		doReturn("Schön gleichmäßig über die Kuppe drücken. ".repeat(12).strip()).when(workout).getDescription();

		byte[] bytes = exporter.export(workout);

		assertThat(new Decode().checkFileIntegrity(new ByteArrayInputStream(bytes))).isTrue();
		WorkoutMesg mesg = decode(bytes).workouts().getFirst();
		assertThat(mesg.getWktDescription()).startsWith("Schön gleichmäßig über").endsWith("…");
		assertThat(mesg.getWktDescription().getBytes(StandardCharsets.UTF_8)).hasSizeBetween(240, 254);
		assertThat(mesg.getWktName()).matches("(🚴)+…");
	}

	@Test
	void keepsTextsThatFitAndNeverSplitsACharacter() {
		assertThat(FitWorkoutExporter.fitText(null)).isNull();
		assertThat(FitWorkoutExporter.fitText("a".repeat(253))).isEqualTo("a".repeat(253));
		assertThat(FitWorkoutExporter.fitText("a".repeat(254))).isEqualTo("a".repeat(250) + "…");
		assertThat(FitWorkoutExporter.fitText("a".repeat(249) + "ü".repeat(9))).isEqualTo("a".repeat(249) + "…");
	}

	@Test
	void writesDurationAndPowerInPercentOfFtp() {
		Decoded decoded = decode(exporter.export(library.findById(5L).orElseThrow()));

		WorkoutStepMesg warmup = decoded.steps().get(0);
		assertThat(warmup.getIntensity()).isEqualTo(Intensity.WARMUP);
		assertThat(warmup.getDurationType()).isEqualTo(WktStepDuration.TIME);
		assertThat(warmup.getTargetType()).isEqualTo(WktStepTarget.POWER);
		assertThat(warmup.getDurationTime()).isEqualTo(120f); // Rampe 50 → 75 % in Blöcken à 2 Minuten
		assertThat(warmup.getCustomTargetPowerLow()).isEqualTo(53L); // fester Wert, kein Bereich
		assertThat(warmup.getCustomTargetPowerHigh()).isEqualTo(53L);

		WorkoutStepMesg interval = decoded.steps().get(5);
		assertThat(interval.getIntensity()).isEqualTo(Intensity.INTERVAL);
		assertThat(interval.getDurationTime()).isEqualTo(720f);
		assertThat(interval.getCustomTargetPowerLow()).isEqualTo(90L);
		assertThat(interval.getCustomTargetPowerHigh()).isEqualTo(90L);
	}

	@Test
	void everyPowerStepHasOneFixedValue() {
		assertThat(library.findAll()).allSatisfy(workout -> assertThat(decode(exporter.export(workout)).steps())
				.as(workout.getTitle())
				.allSatisfy(step -> assertThat(step.getCustomTargetPowerLow()).isEqualTo(step.getCustomTargetPowerHigh())));
	}

	@Test
	void aRampBecomesARisingStaircaseWithTheSameTotalTime() {
		var steps = FitWorkoutExporter.withoutRamps(
				List.of(new io.github.jakobfa.webtechproject.model.WorkoutStep(
						io.github.jakobfa.webtechproject.model.StepKind.WARMUP, 600, 56, 84)));

		assertThat(steps).extracting(io.github.jakobfa.webtechproject.model.WorkoutStep::powerStartPercent)
				.containsExactly(59, 64, 70, 76, 81);
		assertThat(steps).extracting(io.github.jakobfa.webtechproject.model.WorkoutStep::durationSeconds)
				.containsExactly(120, 120, 120, 120, 120);
	}

	@Test
	void writesHeartRateRangesForTrainingWithoutPowerMeter() {
		var heartRate = new HeartRateTargets(List.of(123, 153, 168, 183), 189);

		Decoded decoded = decode(exporter.export(library.findById(5L).orElseThrow(), heartRate));

		WorkoutStepMesg warmup = decoded.steps().get(0); // 50 → 75 % FTP → Zone 2
		assertThat(warmup.getTargetType()).isEqualTo(WktStepTarget.HEART_RATE);
		assertThat(warmup.getCustomTargetHeartRateLow()).isEqualTo(123L + 100);
		assertThat(warmup.getCustomTargetHeartRateHigh()).isEqualTo(152L + 100);

		WorkoutStepMesg interval = decoded.steps().get(1); // 90 % FTP → Zone 3
		assertThat(interval.getCustomTargetHeartRateLow()).isEqualTo(153L + 100);
		assertThat(interval.getCustomTargetHeartRateHigh()).isEqualTo(167L + 100);
	}

	@Test
	void everyLibraryWorkoutCanBeExportedWithHeartRate() {
		var heartRate = new HeartRateTargets(List.of(123, 153, 168, 183), 189);
		assertThat(library.findAll()).allSatisfy(workout -> assertThat(new Decode()
				.checkFileIntegrity(new ByteArrayInputStream(exporter.export(workout, heartRate))))
				.as(workout.getTitle()).isTrue());
	}

	@Test
	void everyLibraryWorkoutCanBeExported() {
		assertThat(library.findAll()).allSatisfy(workout -> {
			byte[] bytes = exporter.export(workout);
			assertThat(new Decode().checkFileIntegrity(new ByteArrayInputStream(bytes)))
					.as(workout.getTitle()).isTrue();
		});
	}

	@Test
	void buildsReadableFileNames() {
		assertThat(FitWorkoutExporter.fileName(library.findById(5L).orElseThrow()))
				.isEqualTo("sweet-spot-3x12.fit");
		assertThat(FitWorkoutExporter.fileName(WorkoutLibrary.longRide(210)))
				.isEqualTo("lange-ausfahrt-3-30-h.fit");
	}

}
