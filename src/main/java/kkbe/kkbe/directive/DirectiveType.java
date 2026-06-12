package kkbe.kkbe.directive;

/**
 * Art einer Crowd-Management-Direktive. (Keine aktive Direktive => Watcher läuft frei.)
 */
public enum DirectiveType {
    /** Zu einem einzelnen Sammelpunkt bewegen. */
    GATHER,
    /** Einer Linie/einem Weg folgen. */
    FOLLOW_PATH,
    /** Einen Bereich (Polygon) meiden / aus ihm fliehen. */
    AVOID,
    /** Eine Sperrlinie/Wand, die nicht überquert werden darf. */
    BLOCK
}
