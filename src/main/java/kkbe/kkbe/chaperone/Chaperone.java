package kkbe.kkbe.chaperone;

import java.util.List;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveType;
import kkbe.kkbe.shared.geo.Geo;
import kkbe.kkbe.shared.location.Location;

/**
 * Ein Helfer, der zu Watchern in Not läuft und ihren Status verbessert.
 *
 * Modus steuert, WEM geholfen wird (überall / nur im Bereich / gar nicht),
 * die ignore-Flags steuern, ob Sperren auf dem Weg überwunden werden dürfen.
 */
public class Chaperone {

    private static final double STEP = 0.0013;

    private final String id;
    private Location location;
    private String targetWatcherId;

    private ChaperoneMode mode = ChaperoneMode.AUTO;
    private List<Location> area = List.of();   // Einsatzbereich (Polygon), nur für AREA

    private boolean ignoreBlockers = true;
    private boolean ignoreZones = true;

    private int rescues = 0;                    // abgeschlossene Einsätze

    public Chaperone(String id, Location location) {
        this.id = id;
        this.location = location;
    }

    /** Darf dieser Chaperone an dieser Stelle helfen? */
    public boolean operatesAt(Location loc) {
        return switch (mode) {
            case OFF -> false;
            case AUTO -> true;
            case AREA -> area.size() >= 3 && Geo.pointInPolygon(loc, area);
        };
    }

    /** Schritt Richtung Ziel – respektiert je nach Einstellung Blocker/Zonen. */
    public void stepToward(Location target, List<Directive> directives) {
        double dLat = target.latitude() - location.latitude();
        double dLng = target.longitude() - location.longitude();
        double distance = Math.sqrt(dLat * dLat + dLng * dLng);
        if (distance == 0) {
            return;
        }
        Location candidate = (distance < STEP)
                ? target
                : new Location(
                        location.latitude() + (dLat / distance) * STEP,
                        location.longitude() + (dLng / distance) * STEP);

        if (!ignoreZones && insideAnyZone(candidate, directives)) {
            return;
        }
        if (!ignoreBlockers && crossesBlocker(location, candidate, directives)) {
            return;
        }
        this.location = candidate;
    }

    public void recordRescue() {
        this.rescues++;
    }

    private static boolean insideAnyZone(Location p, List<Directive> directives) {
        for (Directive d : directives) {
            if (d.type() == DirectiveType.AVOID && d.points().size() >= 3
                    && Geo.pointInPolygon(p, d.points())) {
                return true;
            }
        }
        return false;
    }

    private static boolean crossesBlocker(Location from, Location to, List<Directive> directives) {
        for (Directive d : directives) {
            if (d.type() != DirectiveType.BLOCK) {
                continue;
            }
            List<Location> line = d.points();
            for (int i = 0; i < line.size() - 1; i++) {
                if (Geo.segmentsIntersect(from, to, line.get(i), line.get(i + 1))) {
                    return true;
                }
            }
        }
        return false;
    }

    public void assignTarget(String watcherId) {
        this.targetWatcherId = watcherId;
    }

    public void clearTarget() {
        this.targetWatcherId = null;
    }

    public void setMode(ChaperoneMode mode) {
        this.mode = mode;
    }

    public void setArea(List<Location> area) {
        this.area = (area == null) ? List.of() : List.copyOf(area);
        this.mode = ChaperoneMode.AREA;
    }

    public void setIgnoreBlockers(boolean ignoreBlockers) {
        this.ignoreBlockers = ignoreBlockers;
    }

    public void setIgnoreZones(boolean ignoreZones) {
        this.ignoreZones = ignoreZones;
    }

    public String getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public String getTargetWatcherId() {
        return targetWatcherId;
    }

    public ChaperoneMode getMode() {
        return mode;
    }

    public List<Location> getArea() {
        return area;
    }

    public int getRescues() {
        return rescues;
    }

    public boolean isIgnoreBlockers() {
        return ignoreBlockers;
    }

    public boolean isIgnoreZones() {
        return ignoreZones;
    }
}
