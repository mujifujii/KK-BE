package kkbe.kkbe.chaperone.dto;

import java.util.List;

/**
 * JSON-Body für Chaperone-Einstellungen. chaperoneIds leer => für alle.
 * Null-Felder bleiben unverändert.
 */
public record ChaperoneSettingsRequest(
        List<String> chaperoneIds,
        Boolean ignoreBlockers,
        Boolean ignoreZones
) {
}
