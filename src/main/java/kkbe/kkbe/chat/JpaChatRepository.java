package kkbe.kkbe.chat;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

/**
 * Adapter: erfüllt das ChatRepository-Interface über die echte Datenbank
 * (Spring Data JPA). Übersetzt zwischen Domänen-Record und JPA-Entity.
 */
@Repository
public class JpaChatRepository implements ChatRepository {

    private final ChatMessageJpaRepository jpa;

    public JpaChatRepository(ChatMessageJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ChatMessage save(ChatMessage message) {
        ChatMessageEntity saved = jpa.save(
                new ChatMessageEntity(message.from(), message.to(), message.text(), message.timestamp()));
        return toDomain(saved);
    }

    @Override
    public List<ChatMessage> conversation(String a, String b) {
        return jpa.conversation(a, b).stream().map(JpaChatRepository::toDomain).toList();
    }

    @Override
    public List<ChatMessage> recent(int limit) {
        List<ChatMessage> result = new ArrayList<>(
                jpa.recent(PageRequest.of(0, limit)).stream().map(JpaChatRepository::toDomain).toList());
        // recent() liefert absteigend -> umdrehen für chronologische Reihenfolge
        java.util.Collections.reverse(result);
        return result;
    }

    private static ChatMessage toDomain(ChatMessageEntity e) {
        return new ChatMessage(String.valueOf(e.getId()), e.getSender(), e.getRecipient(),
                e.getContent(), e.getCreatedAt());
    }
}
