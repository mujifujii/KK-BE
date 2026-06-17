package kkbe.kkbe.chat;

import java.util.List;

/**
 * Persistenz-Schnittstelle für Chat-Nachrichten.
 *
 * DB-ready: Aktuell gibt es eine In-Memory-Implementierung. Für eine echte
 * Datenbank genügt eine zweite Implementierung (z.B. JpaChatRepository) –
 * ChatService und Controller bleiben unverändert.
 */
public interface ChatRepository {

    /** Speichert eine Nachricht (vergibt eine id, falls noch keine gesetzt ist). */
    ChatMessage save(ChatMessage message);

    /** Alle Nachrichten zwischen zwei Teilnehmern, chronologisch. */
    List<ChatMessage> conversation(String participantA, String participantB);

    /** Die letzten n Nachrichten (chronologisch) – für den Live-Stream. */
    List<ChatMessage> recent(int limit);
}
