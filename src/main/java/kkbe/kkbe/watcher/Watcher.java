package kkbe.kkbe.watcher;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveType;
import kkbe.kkbe.shared.geo.Geo;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.status.WatcherStatus;

/**
 * Ein Watcher im Feld. Bewegt sich autonom anhand der aktiven Direktiven.
 * Bei Notfall bleibt er stehen; Sperrlinien (BLOCK) kann er nicht überqueren.
 */
public class Watcher {

    private static final double STEP = 0.0009;

    private final String id;
    private Location location;
    private WatcherStatus status;
    private boolean controlled = false;   // true = vom Client gesteuert, Simulator lässt ihn in Ruhe

    public Watcher(String id, Location location) {
        this.id = id;
        this.location = location;
        this.status = WatcherStatus.OK;
    }

    /** Watcher entscheidet selbst, wohin – respektiert dabei Sperrlinien. */
    public void step(List<Directive> directives) {
        if (status == WatcherStatus.EMERGENCY) {
            return;
        }
        Location candidate = desiredNext(directives);
        if (candidate == null || crossesBlocker(location, candidate, directives)) {
            return; // blockiert -> stehen bleiben
        }
        this.location = candidate;
    }

    /** Wunsch-Zielposition (ohne Block-Prüfung). */
    private Location desiredNext(List<Directive> directives) {
        // 1) Flucht aus Sperrzone (Vorrang)
        for (Directive d : directives) {
            if (d.type() == DirectiveType.AVOID && d.appliesTo(id)
                    && d.points().size() >= 3 && Geo.pointInPolygon(location, d.points())) {
                return fleeFrom(Geo.centroid(d.points()));
            }
        }
        // 2) Nächstgelegenes Ziel über alle Sammelpunkte/Wege
        Location best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Directive d : directives) {
            if (!d.appliesTo(id) || d.points().isEmpty()) {
                continue;
            }
            Location target = switch (d.type()) {
                case GATHER -> d.points().get(0);
                case FOLLOW_PATH -> Geo.nearestPointOnPath(location, d.points());
                default -> null;
            };
            if (target == null) {
                continue;
            }
            double distance = Geo.distance(location, target);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = target;
            }
        }
        return best != null ? moveTowards(best) : wander();
    }

    /** Würde der Schritt from->to eine Sperrlinie kreuzen? */
    private boolean crossesBlocker(Location from, Location to, List<Directive> directives) {
        for (Directive d : directives) {
            if (d.type() != DirectiveType.BLOCK || !d.appliesTo(id)) {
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

    /** Ein Chaperone hilft -> Status verbessert sich eine Stufe. */
    public void receiveHelp() {
        this.status = switch (status) {
            case EMERGENCY -> WatcherStatus.HELP_IN_PROGRESS;
            case HELP -> WatcherStatus.HELP_IN_PROGRESS;
            case HELP_IN_PROGRESS -> WatcherStatus.OK;
            case OK -> WatcherStatus.OK;
        };
    }

    private Location moveTowards(Location target) {
        double dLat = target.latitude() - location.latitude();
        double dLng = target.longitude() - location.longitude();
        double distance = Math.sqrt(dLat * dLat + dLng * dLng);
        double jLat = (ThreadLocalRandom.current().nextDouble() - 0.5) * STEP * 0.3;
        double jLng = (ThreadLocalRandom.current().nextDouble() - 0.5) * STEP * 0.3;
        if (distance < STEP) {
            return new Location(target.latitude() + jLat, target.longitude() + jLng);
        }
        return new Location(
                location.latitude() + (dLat / distance) * STEP + jLat,
                location.longitude() + (dLng / distance) * STEP + jLng);
    }

    private Location fleeFrom(Location center) {
        double dLat = location.latitude() - center.latitude();
        double dLng = location.longitude() - center.longitude();
        double distance = Math.sqrt(dLat * dLat + dLng * dLng);
        if (distance == 0) {
            dLat = ThreadLocalRandom.current().nextDouble() - 0.5;
            dLng = ThreadLocalRandom.current().nextDouble() - 0.5;
            distance = Math.sqrt(dLat * dLat + dLng * dLng);
        }
        double fleeStep = STEP * 1.6;
        return new Location(
                location.latitude() + (dLat / distance) * fleeStep,
                location.longitude() + (dLng / distance) * fleeStep);
    }

    private Location wander() {
        return new Location(
                location.latitude() + (ThreadLocalRandom.current().nextDouble() - 0.5) * STEP,
                location.longitude() + (ThreadLocalRandom.current().nextDouble() - 0.5) * STEP);
    }

    public void updateLocation(Location location) {
        this.location = location;
    }

    public void reportStatus(WatcherStatus status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public WatcherStatus getStatus() {
        return status;
    }

    public void setControlled(boolean controlled) {
        this.controlled = controlled;
    }

    public boolean isControlled() {
        return controlled;
    }
}
