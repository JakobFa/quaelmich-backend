package io.github.jakobfa.webtechproject.routes;

/** Untergrund einer Route */
public enum RouteSurface {
	ROAD, GRAVEL, MIXED, MTB;

	/**
	 * Aus Strava: type 6 = Gravel-Fahrt, 7 = Mountainbike; sub_type 1 Straße, 2 MTB, 3 Gravel, 4 Trail, 5 gemischt.
	 * null für Routen, die keine Radrouten sind (Laufen, Gehen, Wandern).
	 */
	public static RouteSurface fromStrava(Integer type, Integer subType) {
		if (type == null || (type != 1 && type != 6 && type != 7)) {
			return null;
		}
		if (type == 6 || Integer.valueOf(3).equals(subType)) {
			return GRAVEL;
		}
		if (type == 7 || Integer.valueOf(2).equals(subType) || Integer.valueOf(4).equals(subType)) {
			return MTB;
		}
		if (Integer.valueOf(5).equals(subType)) {
			return MIXED;
		}
		return ROAD;
	}
}
