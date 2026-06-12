package kkbe.kkbe.chaperone.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import kkbe.kkbe.chaperone.Chaperone;
import kkbe.kkbe.chaperone.ChaperoneMode;
import kkbe.kkbe.shared.location.Location;

/**
 * Verwaltet alle Chaperone (In-Memory) inkl. Modus, Bereich und Sperr-Einstellungen.
 */
@Service
public class ChaperoneService {

    private final Map<String, Chaperone> chaperones = new ConcurrentHashMap<>();

    public Chaperone add(Chaperone chaperone) {
        chaperones.put(chaperone.getId(), chaperone);
        return chaperone;
    }

    public List<Chaperone> getAll() {
        return new ArrayList<>(chaperones.values());
    }

    public void setMode(String id, ChaperoneMode mode) {
        Chaperone c = chaperones.get(id);
        if (c != null && mode != null) {
            c.setMode(mode);
        }
    }

    public void setArea(String id, List<Location> points) {
        Chaperone c = chaperones.get(id);
        if (c != null) {
            c.setArea(points);
        }
    }

    /** Sperr-Einstellungen. chaperoneIds leer => alle. Null-Felder bleiben unverändert. */
    public void updateSettings(List<String> chaperoneIds, Boolean ignoreBlockers, Boolean ignoreZones) {
        Collection<Chaperone> targets = (chaperoneIds == null || chaperoneIds.isEmpty())
                ? chaperones.values()
                : chaperoneIds.stream().map(chaperones::get).filter(Objects::nonNull).toList();

        for (Chaperone chaperone : targets) {
            if (ignoreBlockers != null) {
                chaperone.setIgnoreBlockers(ignoreBlockers);
            }
            if (ignoreZones != null) {
                chaperone.setIgnoreZones(ignoreZones);
            }
        }
    }
}
