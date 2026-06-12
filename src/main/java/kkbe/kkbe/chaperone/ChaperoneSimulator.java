package kkbe.kkbe.chaperone;

import java.util.List;
import java.util.Random;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import kkbe.kkbe.chaperone.service.ChaperoneService;
import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveService;
import kkbe.kkbe.shared.geo.Geo;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.service.WatcherService;
import kkbe.kkbe.watcher.status.WatcherStatus;

/**
 * Steuert die Chaperone: jeder sucht (im erlaubten Bereich) den nächsten Watcher
 * in Not, läuft hin und verbessert dessen Status. Abgeschlossene Einsätze werden
 * gezählt und ins Log geschrieben. Getaktet von der SimulationLoop.
 */
@Component
public class ChaperoneSimulator {

    private static final double HAMBURG_LAT = 53.5511;
    private static final double HAMBURG_LNG = 9.9937;
    private static final int CHAPERONE_COUNT = 6;
    private static final double HELP_RADIUS = 0.0015;

    private final ChaperoneService chaperoneService;
    private final WatcherService watcherService;
    private final DirectiveService directiveService;
    private final HelpLog helpLog;
    private final Random random = new Random();

    public ChaperoneSimulator(ChaperoneService chaperoneService,
                              WatcherService watcherService,
                              DirectiveService directiveService,
                              HelpLog helpLog) {
        this.chaperoneService = chaperoneService;
        this.watcherService = watcherService;
        this.directiveService = directiveService;
        this.helpLog = helpLog;
    }

    @PostConstruct
    public void seedChaperones() {
        for (int i = 1; i <= CHAPERONE_COUNT; i++) {
            double lat = HAMBURG_LAT + (random.nextDouble() - 0.5) * 0.05;
            double lng = HAMBURG_LNG + (random.nextDouble() - 0.5) * 0.07;
            chaperoneService.add(new Chaperone("c" + i, new Location(lat, lng)));
        }
    }

    public void tick() {
        List<Directive> directives = directiveService.getActive();
        List<Watcher> watchers = watcherService.getAllWatchers();

        for (Chaperone chaperone : chaperoneService.getAll()) {
            Watcher target = findNeediest(chaperone, watchers);
            if (target == null) {
                chaperone.clearTarget();
                continue;
            }
            chaperone.assignTarget(target.getId());
            if (Geo.distance(chaperone.getLocation(), target.getLocation()) <= HELP_RADIUS) {
                target.receiveHelp();
                if (target.getStatus() == WatcherStatus.OK) {
                    // Einsatz abgeschlossen -> zählen + loggen
                    chaperone.recordRescue();
                    helpLog.record(chaperone.getId(), target.getId(), System.currentTimeMillis());
                    chaperone.clearTarget();
                }
            } else {
                chaperone.stepToward(target.getLocation(), directives);
            }
        }
    }

    /** Nächster hilfsbedürftiger Watcher im Einsatzbereich; Notfälle bevorzugt. */
    private Watcher findNeediest(Chaperone chaperone, List<Watcher> watchers) {
        Watcher best = null;
        double bestScore = Double.MAX_VALUE;
        for (Watcher watcher : watchers) {
            if (watcher.getStatus() == WatcherStatus.OK) {
                continue;
            }
            if (!chaperone.operatesAt(watcher.getLocation())) {
                continue; // außerhalb des erlaubten Bereichs / Modus OFF
            }
            double distance = Geo.distance(chaperone.getLocation(), watcher.getLocation());
            double score = (watcher.getStatus() == WatcherStatus.EMERGENCY) ? distance * 0.5 : distance;
            if (score < bestScore) {
                bestScore = score;
                best = watcher;
            }
        }
        return best;
    }
}
