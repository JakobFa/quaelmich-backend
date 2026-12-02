package io.github.jakobfa.webtechproject.integration.intervals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;

import io.github.jakobfa.webtechproject.integration.intervals.IntervalsAutoSyncService.SyncAllResult;
import io.github.jakobfa.webtechproject.monitoring.ErrorReporter;

/**
 * Nächtlicher Sync im Backend: um 4 Uhr deutscher Zeit, nie mit Testdaten, ein Fehler stoppt die Anwendung nicht.
 */
class IntervalsNightlyScheduleTest {

	private final IntervalsAutoSyncService autoSync = mock(IntervalsAutoSyncService.class);
	private final ErrorReporter errorReporter = mock(ErrorReporter.class);

	@Test
	void runsTheSyncForAllUsers() {
		when(autoSync.syncAll()).thenReturn(new SyncAllResult(3, 16, 1, 0));

		new IntervalsNightlySchedule(autoSync, errorReporter, false).run();

		verify(autoSync).syncAll();
		verify(errorReporter, never()).report(any(), any());
	}

	@Test
	void neverRunsWithDemoData() {
		new IntervalsNightlySchedule(autoSync, errorReporter, true).run();

		verify(autoSync, never()).syncAll();
	}

	@Test
	void reportsAFailedRunInsteadOfThrowing() {
		RuntimeException failure = new IllegalStateException("Datenbank weg");
		when(autoSync.syncAll()).thenThrow(failure);

		assertThatCode(() -> new IntervalsNightlySchedule(autoSync, errorReporter, false).run())
				.doesNotThrowAnyException();

		verify(errorReporter).report(eq("Nächtlicher Sync (Backend)"), eq(failure));
	}

	@Test
	void defaultRunsAtFourInTheMorningBerlinTimeAllYear() throws Exception {
		Method run = IntervalsNightlySchedule.class.getMethod("run");
		Scheduled scheduled = run.getAnnotation(Scheduled.class);
		assertThat(scheduled.zone()).isEqualTo("Europe/Berlin");
		String cron = scheduled.cron().replaceAll("^\\$\\{[^:]+:(.*)}$", "$1");
		CronExpression expression = CronExpression.parse(cron);
		ZoneId berlin = ZoneId.of("Europe/Berlin");

		// Winter- und Sommerzeit: immer 04:00 Uhr Ortszeit
		ZonedDateTime winter = expression.next(ZonedDateTime.of(LocalDateTime.of(2026, 12, 2, 12, 0), berlin));
		ZonedDateTime summer = expression.next(ZonedDateTime.of(LocalDateTime.of(2027, 7, 1, 12, 0), berlin));
		assertThat(winter.toLocalDateTime()).isEqualTo(LocalDateTime.of(2026, 12, 3, 4, 0));
		assertThat(summer.toLocalDateTime()).isEqualTo(LocalDateTime.of(2027, 7, 2, 4, 0));
	}

}
