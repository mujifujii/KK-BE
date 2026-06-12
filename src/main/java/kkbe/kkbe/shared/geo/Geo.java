package kkbe.kkbe.shared.geo;

import java.util.List;

import kkbe.kkbe.shared.location.Location;

/**
 * Kleine Geometrie-Helfer. lat/lng werden für kurze Distanzen als Ebene behandelt
 * (reicht für eine Stadt-Demo völlig). x = longitude, y = latitude.
 */
public final class Geo {

    private Geo() {
    }

    public static double distance(Location a, Location b) {
        double dLat = a.latitude() - b.latitude();
        double dLng = a.longitude() - b.longitude();
        return Math.sqrt(dLat * dLat + dLng * dLng);
    }

    public static Location centroid(List<Location> points) {
        double lat = 0, lng = 0;
        for (Location l : points) {
            lat += l.latitude();
            lng += l.longitude();
        }
        return new Location(lat / points.size(), lng / points.size());
    }

    /** Nächstgelegener Punkt auf dem Linienzug. */
    public static Location nearestPointOnPath(Location p, List<Location> path) {
        if (path.size() == 1) {
            return path.get(0);
        }
        Location best = path.get(0);
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < path.size() - 1; i++) {
            Location projection = projectOntoSegment(p, path.get(i), path.get(i + 1));
            double d = squaredDistance(p, projection);
            if (d < bestDistance) {
                bestDistance = d;
                best = projection;
            }
        }
        return best;
    }

    /** Ray-Casting: liegt p im Polygon? */
    public static boolean pointInPolygon(Location p, List<Location> polygon) {
        boolean inside = false;
        int n = polygon.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = polygon.get(i).longitude(), yi = polygon.get(i).latitude();
            double xj = polygon.get(j).longitude(), yj = polygon.get(j).latitude();
            boolean intersect = ((yi > p.latitude()) != (yj > p.latitude()))
                    && (p.longitude() < (xj - xi) * (p.latitude() - yi) / (yj - yi) + xi);
            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }

    /** Schneiden sich die Strecken a-b und c-d? (einfacher Orientierungstest) */
    public static boolean segmentsIntersect(Location a, Location b, Location c, Location d) {
        double d1 = cross(c, d, a);
        double d2 = cross(c, d, b);
        double d3 = cross(a, b, c);
        double d4 = cross(a, b, d);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0))
                && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }

    /** Kreuzprodukt (b-a) x (c-a). */
    private static double cross(Location a, Location b, Location c) {
        return (b.longitude() - a.longitude()) * (c.latitude() - a.latitude())
                - (b.latitude() - a.latitude()) * (c.longitude() - a.longitude());
    }

    private static Location projectOntoSegment(Location p, Location a, Location b) {
        double ax = a.longitude(), ay = a.latitude();
        double bx = b.longitude(), by = b.latitude();
        double dx = bx - ax, dy = by - ay;
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared == 0) {
            return a;
        }
        double t = ((p.longitude() - ax) * dx + (p.latitude() - ay) * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        return new Location(ay + t * dy, ax + t * dx);
    }

    private static double squaredDistance(Location p, Location q) {
        double dLat = p.latitude() - q.latitude();
        double dLng = p.longitude() - q.longitude();
        return dLat * dLat + dLng * dLng;
    }
}
