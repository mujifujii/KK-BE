package kkbe.kkbe.simulation;

import java.util.List;
import java.util.Random;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveService;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.service.WatcherService;
import kkbe.kkbe.watcher.status.WatcherStatus;

/**
 * Legt 100 Watcher in Hamburg an. Die Bewegung entscheidet der Watcher selbst
 * (Watcher.step); hier kommen nur die zufälligen Zwischenfälle dazu.
 * Getaktet wird von der zentralen SimulationLoop.
 */
@Component
public class WatcherSimulator {

    private static final double HAMBURG_LAT = 53.5511;
    private static final double HAMBURG_LNG = 9.9937;
    private static final int WATCHER_COUNT = 100;
    private static final double SPREAD_LAT = 0.08;
    private static final double SPREAD_LNG = 0.13;

    private final WatcherService watcherService;
    private final DirectiveService directiveService;
    private final Random random = new Random();

    public WatcherSimulator(WatcherService watcherService, DirectiveService directiveService) {
        this.watcherService = watcherService;
        this.directiveService = directiveService;
    }

    @PostConstruct
    public void seedWatchers() {
        for (int i = 1; i <= WATCHER_COUNT; i++) {
            double lat = HAMBURG_LAT + (random.nextDouble() - 0.5) * SPREAD_LAT;
            double lng = HAMBURG_LNG + (random.nextDouble() - 0.5) * SPREAD_LNG;
            watcherService.addWatcher(new Watcher("w" + i, new Location(lat, lng)));
        }
    }

    public void tick() {
        List<Directive> directives = directiveService.getActive();
        for (Watcher watcher : watcherService.getAllWatchers()) {
            if (watcher.isControlled()) {
                continue; // vom Client gesteuert -> Simulator fasst ihn nicht an
            }
            watcher.step(directives);
            maybeEscalate(watcher);
        }
    }

    /** Nur aus OK heraus eskalieren – Erholung übernehmen die Chaperone. */
    private void maybeEscalate(Watcher watcher) {
        if (watcher.getStatus() != WatcherStatus.OK) {
            return;
        }
        int roll = random.nextInt(1000);
        if (roll < 1) {
            watcher.reportStatus(WatcherStatus.EMERGENCY);
        } else if (roll < 5) {
            watcher.reportStatus(WatcherStatus.HELP);
        }
    }
}
