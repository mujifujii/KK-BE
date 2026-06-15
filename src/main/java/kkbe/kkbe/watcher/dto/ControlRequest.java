package kkbe.kkbe.watcher.dto;

/** JSON-Body: übernimmt (true) oder gibt frei (false) die Client-Steuerung eines Watchers. */
public record ControlRequest(boolean controlled) {
}
