package io.github.jakobfa.webtechproject.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class RouteShapeTest {

	/** Runde um einen Punkt in Berlin, ein GPS-Punkt je Sekunde */
	private static List<double[]> loop(int count, double radius) {
		List<double[]> points = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			double angle = 2 * Math.PI * i / count;
			points.add(new double[] { 52.5 + radius * Math.sin(angle), 13.4 + radius * Math.cos(angle) });
		}
		return points;
	}

	@Test
	void machtAusEinerLangenFahrtEineSchlankeLinie() {
		RouteShape.Route route = RouteShape.of(loop(14_400, 0.2));

		assertThat(route).isNotNull();
		assertThat(route.points()).hasSizeBetween(20, RouteShape.MAX_POINTS);
		// Anfang und Ende bleiben, gerundet auf 5 Nachkommastellen
		assertThat(route.points().getFirst()).containsExactly(52.5, 13.6);
	}

	@Test
	void geradeStreckenBrauchenNurIhreEnden() {
		List<double[]> line = new ArrayList<>();
		for (int i = 0; i <= 1000; i++) {
			line.add(new double[] { 52.5 + i * 0.0001, 13.4 });
		}
		assertThat(RouteShape.of(line).points()).hasSize(2);
	}

	@Test
	void ohneGpsOderAufDerStelleKeineRoute() {
		assertThat(RouteShape.of(List.of())).isNull();
		// Rolle mit GPS-Fix: alle Punkte fast an derselben Stelle
		assertThat(RouteShape.of(loop(3600, 0.0002))).isNull();
		// 0,0 ist ein fehlender Fix, kein Punkt im Golf von Guinea
		List<double[]> zeros = new ArrayList<>();
		for (int i = 0; i < 100; i++) {
			zeros.add(new double[] { 0, 0 });
		}
		assertThat(RouteShape.of(zeros)).isNull();
	}

}
