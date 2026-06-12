package kkbe.kkbe.orchestrator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.directive.DirectiveService;
import kkbe.kkbe.directive.DirectiveType;
import kkbe.kkbe.orchestrator.Orchestrator;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.service.WatcherService;

/**
 * Anwendungslogik der Leitstelle. Koordiniert über WatcherService und DirectiveService.
 */
@Service
public class OrchestratorService {

    private final WatcherService watcherService;
    private final DirectiveService directiveService;

    private final Orchestrator orchestrator = new Orchestrator("orch-1", "Leitstelle");

    public OrchestratorService(WatcherService watcherService, DirectiveService directiveService) {
        this.watcherService = watcherService;
        this.directiveService = directiveService;
    }

    public Orchestrator getOrchestrator() {
        return orchestrator;
    }

    public Watcher onboardWatcher(Watcher watcher) {
        return watcherService.addWatcher(watcher);
    }

    public List<Watcher> getWatchers() {
        return watcherService.getAllWatchers();
    }

    // --- Crowd-Management-Direktiven (mehrere gleichzeitig) ---

    public Directive assignDirective(DirectiveType type, List<Location> points, List<String> watcherIds) {
        return directiveService.add(type, points, watcherIds);
    }

    public List<Directive> listDirectives() {
        return directiveService.getActive();
    }

    public boolean removeDirective(String id) {
        return directiveService.remove(id);
    }

    public void clearDirectives() {
        directiveService.clearAll();
    }
}
