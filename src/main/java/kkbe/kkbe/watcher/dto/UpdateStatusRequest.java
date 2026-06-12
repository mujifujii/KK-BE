package kkbe.kkbe.watcher.dto;

import kkbe.kkbe.watcher.status.WatcherStatus;

/**
 * JSON-Body zum Melden eines neuen Watcher-Status, z.B. {"status":"HELP"}.
 */
public record UpdateStatusRequest(WatcherStatus status) {
}
