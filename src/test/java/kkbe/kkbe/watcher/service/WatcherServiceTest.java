package kkbe.kkbe.watcher.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.status.WatcherStatus;

class WatcherServiceTest {

    @Test
    void addAndFind() {
        WatcherService service = new WatcherService();
        service.addWatcher(new Watcher("w1", new Location(1, 2)));

        assertThat(service.findWatcherById("w1")).isNotNull();
        assertThat(service.findWatcherById("unbekannt")).isNull();
        assertThat(service.getAllWatchers()).hasSize(1);
    }

    @Test
    void updateLocationAndStatus() {
        WatcherService service = new WatcherService();
        service.addWatcher(new Watcher("w1", new Location(0, 0)));

        service.updateLocation("w1", new Location(5, 5));
        assertThat(service.findWatcherById("w1").getLocation()).isEqualTo(new Location(5, 5));

        service.reportStatus("w1", WatcherStatus.HELP);
        assertThat(service.findWatcherById("w1").getStatus()).isEqualTo(WatcherStatus.HELP);
    }

    @Test
    void updateUnknownWatcherReturnsNull() {
        WatcherService service = new WatcherService();
        assertThat(service.updateLocation("x", new Location(0, 0))).isNull();
        assertThat(service.reportStatus("x", WatcherStatus.OK)).isNull();
    }
}
