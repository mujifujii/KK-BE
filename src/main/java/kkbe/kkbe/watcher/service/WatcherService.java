package kkbe.kkbe.watcher.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.status.WatcherStatus;

/**
 * Verwaltet alle Watcher. Einzige Quelle der Wahrheit (In-Memory-Speicher).
 * ConcurrentHashMap, weil ein @Service ein Singleton ist und von mehreren
 * HTTP-Threads gleichzeitig benutzt wird.
 */
@Service
public class WatcherService {

    private final Map<String, Watcher> watcherDirectory = new ConcurrentHashMap<>();

    /** Legt einen Watcher an (bzw. ersetzt einen mit gleicher id) und gibt ihn zurück. */
    public Watcher addWatcher(Watcher watcher) {
        watcherDirectory.put(watcher.getId(), watcher);
        return watcher;
    }

    /** Findet einen Watcher per id, oder null wenn es ihn nicht gibt. */
    public Watcher findWatcherById(String id) {
        return watcherDirectory.get(id);
    }

    /** Liefert alle Watcher als (kopierte) Liste. */
    public List<Watcher> getAllWatchers() {
        return new ArrayList<>(watcherDirectory.values());
    }

    /** Aktualisiert die Position eines Watchers. Gibt null zurück, wenn unbekannt. */
    public Watcher updateLocation(String id, Location location) {
        Watcher watcher = watcherDirectory.get(id);
        if (watcher == null) {
            return null;
        }
        watcher.updateLocation(location);
        return watcher;
    }

    /** Setzt das Steuer-Flag (Client übernimmt / gibt frei). Gibt null zurück, wenn unbekannt. */
    public Watcher setControlled(String id, boolean controlled) {
        Watcher watcher = watcherDirectory.get(id);
        if (watcher == null) {
            return null;
        }
        watcher.setControlled(controlled);
        return watcher;
    }

    /** Setzt den Status eines Watchers. Gibt null zurück, wenn unbekannt. */
    public Watcher reportStatus(String id, WatcherStatus status) {
        Watcher watcher = watcherDirectory.get(id);
        if (watcher == null) {
            return null;
        }
        watcher.reportStatus(status);
        return watcher;
    }
}
