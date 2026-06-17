package kkbe.kkbe.chat;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Anwendungslogik für den Chat. Kennt nur das Repository-Interface,
 * nicht die konkrete Speicherart (In-Memory oder später DB).
 */
@Service
public class ChatService {

    private final ChatRepository repository;

    public ChatService(ChatRepository repository) {
        this.repository = repository;
    }

    /** Sendet eine Nachricht von -> an. Leere Felder werden abgelehnt. */
    public ChatMessage send(String from, String to, String text) {
        if (from == null || from.isBlank() || to == null || to.isBlank()) {
            throw new IllegalArgumentException("from und to sind erforderlich");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text darf nicht leer sein");
        }
        return repository.save(new ChatMessage(null, from, to, text.trim(), System.currentTimeMillis()));
    }

    public List<ChatMessage> conversation(String a, String b) {
        return repository.conversation(a, b);
    }

    public List<ChatMessage> recent(int limit) {
        return repository.recent(limit);
    }
}
