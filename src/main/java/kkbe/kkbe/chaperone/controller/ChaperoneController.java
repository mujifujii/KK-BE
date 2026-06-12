package kkbe.kkbe.chaperone.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import kkbe.kkbe.chaperone.Chaperone;
import kkbe.kkbe.chaperone.dto.ChaperoneSettingsRequest;
import kkbe.kkbe.chaperone.dto.SetAreaRequest;
import kkbe.kkbe.chaperone.dto.SetModeRequest;
import kkbe.kkbe.chaperone.service.ChaperoneService;

/**
 * REST-Schnittstelle für Chaperone (lesen + Steuerung).
 */
@RestController
@RequestMapping("/chaperones")
public class ChaperoneController {

    private final ChaperoneService chaperoneService;

    public ChaperoneController(ChaperoneService chaperoneService) {
        this.chaperoneService = chaperoneService;
    }

    @GetMapping
    public List<Chaperone> getAll() {
        return chaperoneService.getAll();
    }

    /** Sperr-Einstellungen (Blocker/Zonen ignorieren). chaperoneIds leer => alle. */
    @PostMapping("/settings")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSettings(@RequestBody ChaperoneSettingsRequest request) {
        chaperoneService.updateSettings(request.chaperoneIds(), request.ignoreBlockers(), request.ignoreZones());
    }

    /** Modus eines Helfers setzen (AUTO / AREA / OFF). */
    @PostMapping("/{id}/mode")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setMode(@PathVariable String id, @RequestBody SetModeRequest request) {
        chaperoneService.setMode(id, request.mode());
    }

    /** Einsatzbereich eines Helfers setzen (aktiviert Modus AREA). */
    @PutMapping("/{id}/area")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setArea(@PathVariable String id, @RequestBody SetAreaRequest request) {
        chaperoneService.setArea(id, request.points());
    }
}
