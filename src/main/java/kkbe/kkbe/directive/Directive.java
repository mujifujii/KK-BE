package kkbe.kkbe.directive;

import java.util.List;

import kkbe.kkbe.shared.location.Location;

/**
 * Eine aktive Anweisung des Orchestrators. Bedeutung von points je Typ:
 * GATHER = 1 Zielpunkt, FOLLOW_PATH = Linienzug, AVOID = Polygon, BLOCK = Sperrlinie.
 * watcherIds leer => gilt für alle Watcher. id zum gezielten Entfernen.
 */
public record Directive(String id, DirectiveType type, List<Location> points, List<String> watcherIds) {

    public boolean appliesTo(String watcherId) {
        return watcherIds == null || watcherIds.isEmpty() || watcherIds.contains(watcherId);
    }
}
