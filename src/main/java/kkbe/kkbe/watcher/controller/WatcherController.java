package kkbe.kkbe.watcher.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import kkbe.kkbe.shared.location.Location;
import kkbe.kkbe.watcher.Watcher;
import kkbe.kkbe.watcher.dto.ControlRequest;
import kkbe.kkbe.watcher.dto.CreateWatcherRequest;
import kkbe.kkbe.watcher.dto.UpdateLocationRequest;
import kkbe.kkbe.watcher.dto.UpdateStatusRequest;
import kkbe.kkbe.watcher.service.WatcherService;

/**
 * REST-Schnittstelle für Watcher (feld-seitig: anlegen, abfragen, melden).
 * Dünner Controller: keine Logik, nur HTTP -> Service.
 */
@RestController
@RequestMapping("/watchers")
public class WatcherController {

    private final WatcherService watcherService;

    public WatcherController(WatcherService watcherService) {
        this.watcherService = watcherService;
    }

    /** GET /watchers -> alle Watcher. */
    @GetMapping
    public List<Watcher> getAllWatchers() {
        return watcherService.getAllWatchers();
    }

    /** GET /watchers/{id} -> ein Watcher (404, wenn nicht vorhanden). */
    @GetMapping("/{id}")
    public Watcher getWatcherById(@PathVariable String id) {
        Watcher watcher = watcherService.findWatcherById(id);
        if (watcher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Watcher nicht gefunden: " + id);
        }
        return watcher;
    }

    /** POST /watchers -> neuen Watcher anlegen. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Watcher createWatcher(@RequestBody CreateWatcherRequest request) {
        Location location = new Location(request.latitude(), request.longitude());
        Watcher watcher = new Watcher(request.id(), location);
        return watcherService.addWatcher(watcher);
    }

    /** PATCH /watchers/{id}/location -> Position aktualisieren. */
    @PatchMapping("/{id}/location")
    public Watcher updateLocation(@PathVariable String id, @RequestBody UpdateLocationRequest request) {
        Location location = new Location(request.latitude(), request.longitude());
        Watcher watcher = watcherService.updateLocation(id, location);
        if (watcher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Watcher nicht gefunden: " + id);
        }
        return watcher;
    }

    /** PATCH /watchers/{id}/status -> Status melden. */
    @PatchMapping("/{id}/status")
    public Watcher updateStatus(@PathVariable String id, @RequestBody UpdateStatusRequest request) {
        Watcher watcher = watcherService.reportStatus(id, request.status());
        if (watcher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Watcher nicht gefunden: " + id);
        }
        return watcher;
    }

    /** POST /watchers/{id}/control -> Client übernimmt (true) oder gibt frei (false). */
    @PostMapping("/{id}/control")
    public Watcher setControl(@PathVariable String id, @RequestBody ControlRequest request) {
        Watcher watcher = watcherService.setControlled(id, request.controlled());
        if (watcher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Watcher nicht gefunden: " + id);
        }
        return watcher;
    }
}
