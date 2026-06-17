package kkbe.kkbe.position;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import kkbe.kkbe.watcher.service.WatcherService;

/**
 * Schreibt alle 10 Sekunden die aktuellen Positionen aller Watcher in die DB
 * (Bewegungs-Historie). Im Test-Profil deaktiviert.
 */
@Component
@Profile("!test")
public class PositionRecorder {

    private final WatcherService watcherService;
    private final PositionSampleRepository repository;

    public PositionRecorder(WatcherService watcherService, PositionSampleRepository repository) {
        this.watcherService = watcherService;
        this.repository = repository;
    }

    @Scheduled(fixedRate = 10000)
    public void record() {
        long now = System.currentTimeMillis();
        List<PositionSampleEntity> batch = watcherService.getAllWatchers().stream()
                .map(w -> new PositionSampleEntity(
                        w.getId(),
                        w.getLocation().latitude(),
                        w.getLocation().longitude(),
                        w.getStatus().name(),
                        now))
                .toList();
        repository.saveAll(batch);
    }
}
