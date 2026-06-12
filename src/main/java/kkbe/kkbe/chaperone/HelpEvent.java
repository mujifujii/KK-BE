package kkbe.kkbe.chaperone;

/**
 * Ein Eintrag im Einsatz-Log: welcher Chaperone hat wann welchen Watcher versorgt.
 */
public record HelpEvent(String chaperoneId, String watcherId, long timestamp) {
}
