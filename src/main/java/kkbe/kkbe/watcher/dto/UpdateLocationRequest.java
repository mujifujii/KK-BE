package kkbe.kkbe.watcher.dto;

/**
 * JSON-Body zum Aktualisieren der Watcher-Position.
 */
public record UpdateLocationRequest(double latitude, double longitude) {
}
