package kkbe.kkbe.chaperone.dto;

import kkbe.kkbe.chaperone.ChaperoneMode;

/** JSON-Body zum Setzen des Helfer-Modus. */
public record SetModeRequest(ChaperoneMode mode) {
}
