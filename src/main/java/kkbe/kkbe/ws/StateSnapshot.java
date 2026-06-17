package kkbe.kkbe.ws;

import java.util.List;

import kkbe.kkbe.chaperone.Chaperone;
import kkbe.kkbe.chaperone.HelpEvent;
import kkbe.kkbe.chat.ChatMessage;
import kkbe.kkbe.directive.Directive;
import kkbe.kkbe.watcher.Watcher;

/**
 * Momentaufnahme des Gesamtzustands, die per WebSocket gepusht wird.
 */
public record StateSnapshot(
        List<Watcher> watchers,
        List<Chaperone> chaperones,
        List<Directive> directives,
        List<HelpEvent> log,
        List<ChatMessage> chat
) {
}
