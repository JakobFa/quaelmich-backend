package io.github.jakobfa.webtechproject.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Macht aus den GPS-Punkten einer Fahrt eine schlanke Linie zum Zeichnen: nur die Form, ohne Karte. Punkte, die auf
 * der Linie kaum etwas ändern, fallen weg (Douglas-Peucker), Koordinaten werden auf 5 Nachkommastellen (~1 m) gerundet.
 */
public final class RouteShape {

	/** So viele Punkte reichen für eine Linie auf dem Overlay */
	public static final int MAX_POINTS = 400;
	/** Weniger Punkte sind keine Route (z. B. GPS-Fix auf der Rolle) */
	static final int MIN_POINTS = 10;
	/** Unter dieser Ausdehnung (Grad, ~300 m) war es keine Fahrt draußen */
	static final double MIN_EXTENT = 0.003;

	/** Gefahrene Route als [Breite, Länge] */
	public record Route(List<double[]> points) {
	}

	private RouteShape() {
	}

	/** Vereinfachte Route; null, wenn die Punkte keine Fahrt draußen ergeben */
	public static Route of(List<double[]> raw) {
		List<double[]> points = raw.stream()
				.filter(point -> point.length == 2 && Math.abs(point[0]) <= 90 && Math.abs(point[1]) <= 180
						&& !(point[0] == 0 && point[1] == 0))
				.toList();
		if (points.size() < MIN_POINTS) {
			return null;
		}
		double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE, minLng = Double.MAX_VALUE,
				maxLng = -Double.MAX_VALUE;
		for (double[] point : points) {
			minLat = Math.min(minLat, point[0]);
			maxLat = Math.max(maxLat, point[0]);
			minLng = Math.min(minLng, point[1]);
			maxLng = Math.max(maxLng, point[1]);
		}
		// Länge auf die Breite umrechnen, damit die Toleranz in beide Richtungen gleich groß ist
		double cos = Math.cos(Math.toRadians((minLat + maxLat) / 2));
		double extent = Math.max(maxLat - minLat, (maxLng - minLng) * cos);
		if (extent < MIN_EXTENT) {
			return null;
		}
		List<double[]> simplified = points;
		for (double tolerance = extent / 1000; ; tolerance *= 1.5) {
			simplified = simplify(points, tolerance, cos);
			if (simplified.size() <= MAX_POINTS) {
				break;
			}
		}
		return new Route(simplified.stream().map(point -> new double[] { round(point[0]), round(point[1]) })
				.toList());
	}

	private static double round(double value) {
		return Math.round(value * 100_000) / 100_000.0;
	}

	/** Douglas-Peucker ohne Rekursion (lange Fahrten haben zehntausende Punkte) */
	static List<double[]> simplify(List<double[]> points, double tolerance, double cos) {
		int n = points.size();
		boolean[] keep = new boolean[n];
		keep[0] = true;
		keep[n - 1] = true;
		ArrayList<int[]> stack = new ArrayList<>();
		stack.add(new int[] { 0, n - 1 });
		while (!stack.isEmpty()) {
			int[] range = stack.removeLast();
			int from = range[0];
			int to = range[1];
			double max = 0;
			int index = -1;
			for (int i = from + 1; i < to; i++) {
				double distance = distance(points.get(i), points.get(from), points.get(to), cos);
				if (distance > max) {
					max = distance;
					index = i;
				}
			}
			if (index >= 0 && max > tolerance) {
				keep[index] = true;
				stack.add(new int[] { from, index });
				stack.add(new int[] { index, to });
			}
		}
		List<double[]> result = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			if (keep[i]) {
				result.add(points.get(i));
			}
		}
		return result;
	}

	/** Abstand des Punkts von der Strecke a–b in Grad Breite */
	private static double distance(double[] point, double[] a, double[] b, double cos) {
		double px = point[1] * cos, py = point[0];
		double ax = a[1] * cos, ay = a[0];
		double bx = b[1] * cos, by = b[0];
		double dx = bx - ax, dy = by - ay;
		double length = dx * dx + dy * dy;
		double t = length == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / length));
		double x = ax + t * dx - px, y = ay + t * dy - py;
		return Math.sqrt(x * x + y * y);
	}

}
