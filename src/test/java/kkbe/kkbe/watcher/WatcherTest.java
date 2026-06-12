package kkbe.kkbe.watcher;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveType;
import kkbe.kkbe.shared.geo.Geo;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.status.WatcherStatus;

class WatcherTest {

    @Test
    void emergencyWatcherDoesNotMove() {
        Watcher w = new Watcher("w1", new Location(53.5, 9.9));
        w.reportStatus(WatcherStatus.EMERGENCY);
        Location before = w.getLocation();

        w.step(List.of());

        assertThat(w.getLocation()).isEqualTo(before);
    }

    @Test
    void receiveHelpProgressesStatusBackToOk() {
        Watcher w = new Watcher("w1", new Location(0, 0));
        w.reportStatus(WatcherStatus.EMERGENCY);

        w.receiveHelp();
        assertThat(w.getStatus()).isEqualTo(WatcherStatus.HELP_IN_PROGRESS);
        w.receiveHelp();
        assertThat(w.getStatus()).isEqualTo(WatcherStatus.OK);
        w.receiveHelp();
        assertThat(w.getStatus()).isEqualTo(WatcherStatus.OK);
    }

    @Test
    void movesTowardsGatherPoint() {
        Watcher w = new Watcher("w1", new Location(0, 0));
        Location goal = new Location(1, 1);
        Directive gather = new Directive("d1", DirectiveType.GATHER, List.of(goal), List.of());

        double before = Geo.distance(w.getLocation(), goal);
        w.step(List.of(gather));
        double after = Geo.distance(w.getLocation(), goal);

        assertThat(after).isLessThan(before);
    }

    @Test
    void fleesFromAvoidZone() {
        Location center = new Location(0, 0);
        List<Location> zone = List.of(
                new Location(-1, -1), new Location(-1, 1),
                new Location(1, 1), new Location(1, -1));
        Watcher w = new Watcher("w1", new Location(0, 0)); // im Zentrum der Zone
        Directive avoid = new Directive("d1", DirectiveType.AVOID, zone, List.of());

        w.step(List.of(avoid));

        assertThat(Geo.distance(w.getLocation(), center)).isGreaterThan(0.0);
    }
}
