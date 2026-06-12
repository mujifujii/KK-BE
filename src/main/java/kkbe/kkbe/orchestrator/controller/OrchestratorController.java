package kkbe.kkbe.orchestrator.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.orchestrator.Orchestrator;
import kkbe.kkbe.orchestrator.dto.AssignDirectiveRequest;
import kkbe.kkbe.orchestrator.service.OrchestratorService;
import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.dto.CreateWatcherRequest;

/**
 * REST-Schnittstelle der Leitstelle (koordinator-seitig).
 */
@RestController
@RequestMapping("/orchestrator")
public class OrchestratorController {

    private final OrchestratorService orchestratorService;

    public OrchestratorController(OrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @GetMapping
    public Orchestrator getOrchestrator() {
        return orchestratorService.getOrchestrator();
    }

    @GetMapping("/watchers")
    public List<Watcher> getWatchers() {
        return orchestratorService.getWatchers();
    }

    @PostMapping("/watchers")
    @ResponseStatus(HttpStatus.CREATED)
    public Watcher onboardWatcher(@RequestBody CreateWatcherRequest request) {
        Location location = new Location(request.latitude(), request.longitude());
        return orchestratorService.onboardWatcher(new Watcher(request.id(), location));
    }

    // --- Direktiven ---

    /** Alle aktiven Direktiven. */
    @GetMapping("/directives")
    public List<Directive> listDirectives() {
        return orchestratorService.listDirectives();
    }

    /** Neue Direktive (an Auswahl oder global) hinzufügen. */
    @PostMapping("/directive")
    @ResponseStatus(HttpStatus.CREATED)
    public Directive assignDirective(@RequestBody AssignDirectiveRequest request) {
        return orchestratorService.assignDirective(request.type(), request.points(), request.watcherIds());
    }

    /** Eine bestimmte Direktive entfernen. */
    @DeleteMapping("/directive/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDirective(@PathVariable String id) {
        orchestratorService.removeDirective(id);
    }

    /** Alle Direktiven aufheben. */
    @DeleteMapping("/directive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearDirectives() {
        orchestratorService.clearDirectives();
    }
}
