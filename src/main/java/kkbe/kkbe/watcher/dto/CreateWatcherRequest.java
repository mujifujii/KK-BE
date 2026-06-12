package kkbe.kkbe.watcher.dto;

/**
 * Eingehende Daten zum Anlegen eines Watchers (JSON-Body des POST).
 * Bewusst getrennt vom Domänenmodell Watcher -> Außenwelt sieht nicht das Modell.
 *
 * Passe die Felder an, falls du den Watcher anders anlegen willst
 * (z.B. name ergänzen oder id serverseitig generieren statt mitschicken).
 */
public record CreateWatcherRequest(
        String id,
        double latitude,
        double longitude
) {
}
