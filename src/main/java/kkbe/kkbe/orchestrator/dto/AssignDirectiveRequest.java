package kkbe.kkbe.orchestrator.dto;

import java.util.List;

import kkbe.kkbe.directive.DirectiveType;
import kkbe.kkbe.shared.location.Location;

/**
 * JSON-Body zum Zuweisen einer Direktive.
 * watcherIds leer => gilt global für alle.
 */
public record AssignDirectiveRequest(
        DirectiveType type,
        List<Location> points,
        List<String> watcherIds
) {
}
