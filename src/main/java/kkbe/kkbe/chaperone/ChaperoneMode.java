package kkbe.kkbe.chaperone;

/**
 * Arbeitsmodus eines Chaperones.
 */
public enum ChaperoneMode {
    /** Hilft automatisch überall. */
    AUTO,
    /** Hilft nur Personen innerhalb seines zugewiesenen Bereichs. */
    AREA,
    /** Pausiert – hilft niemandem. */
    OFF
}
