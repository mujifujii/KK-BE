package kkbe.kkbe.shared.geo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.shared.location.Location;

class GeoTest {

    @Test
    void distanceIsEuclidean() {
        assertThat(Geo.distance(new Location(0, 0), new Location(0, 3))).isEqualTo(3.0);
    }

    @Test
    void pointInPolygonInsideAndOutside() {
        List<Location> square = List.of(
                new Location(0, 0), new Location(0, 10),
                new Location(10, 10), new Location(10, 0));
        assertThat(Geo.pointInPolygon(new Location(5, 5), square)).isTrue();
        assertThat(Geo.pointInPolygon(new Location(20, 20), square)).isFalse();
    }

    @Test
    void segmentsIntersectWhenCrossing() {
        assertThat(Geo.segmentsIntersect(
                new Location(0, 0), new Location(10, 10),
                new Location(0, 10), new Location(10, 0))).isTrue();
    }

    @Test
    void segmentsDoNotIntersectWhenApart() {
        assertThat(Geo.segmentsIntersect(
                new Location(0, 0), new Location(1, 1),
                new Location(5, 5), new Location(6, 6))).isFalse();
    }

    @Test
    void nearestPointOnPathProjectsOntoSegment() {
        List<Location> path = List.of(new Location(0, 0), new Location(0, 10));
        Location nearest = Geo.nearestPointOnPath(new Location(5, 5), path);
        assertThat(nearest.latitude()).isEqualTo(0.0);
        assertThat(nearest.longitude()).isEqualTo(5.0);
    }
}
