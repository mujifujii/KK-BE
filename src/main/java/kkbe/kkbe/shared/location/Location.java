package kkbe.kkbe.shared.location;

/**
 * Geografische Position (WGS84). Wertobjekt (immutable) -> als record.
 */
public record Location(double latitude, double longitude) {
}
