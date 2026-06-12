package kkbe.kkbe.chaperone.dto;

import java.util.List;

import kkbe.kkbe.shared.location.Location;

/** JSON-Body zum Setzen des Einsatzbereichs (Polygon). Setzt zugleich Modus AREA. */
public record SetAreaRequest(List<Location> points) {
}
