package kkbe.kkbe.chat;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-Memory-Variante des ChatRepository (für Unit-Tests). Im laufenden Betrieb
 * wird die JPA-Variante (JpaChatRepository) verwendet.
 */
public class InMemoryChatRepository implements ChatRepository {

    private final List<ChatMessage> messages = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public ChatMessage save(ChatMessage message) {
        ChatMessage stored = (message.id() == null)
                ? new ChatMessage("m" + sequence.incrementAndGet(),
                        message.from(), message.to(), message.text(), message.timestamp())
                : message;
        messages.add(stored);
        return stored;
    }

    @Override
    public List<ChatMessage> conversation(String a, String b) {
        return messages.stream()
                .filter(m -> (m.from().equals(a) && m.to().equals(b))
                        || (m.from().equals(b) && m.to().equals(a)))
                .sorted(Comparator.comparingLong(ChatMessage::timestamp))
                .toList();
    }

    @Override
    public List<ChatMessage> recent(int limit) {
        int size = messages.size();
        return List.copyOf(messages.subList(Math.max(0, size - limit), size));
    }
}
