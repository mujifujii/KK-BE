package kkbe.kkbe.chat;

/**
 * Eine Chat-Nachricht zwischen zwei Teilnehmern (Orchestrator "orch-1",
 * Chaperone "c…", Watcher "w…"). id ist beim Erstellen null und wird vom
 * Repository vergeben (so wie es später eine DB täte).
 */
public record ChatMessage(String id, String from, String to, String text, long timestamp) {
}
