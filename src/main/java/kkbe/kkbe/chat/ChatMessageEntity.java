package kkbe.kkbe.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Datenbank-Abbild einer Chat-Nachricht. Eigene Spaltennamen (sender/recipient/
 * content), um SQL-Schlüsselwörter wie "from"/"to" zu vermeiden.
 */
@Entity
@Table(name = "chat_messages")
public class ChatMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sender;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(name = "created_at", nullable = false)
    private long createdAt;

    protected ChatMessageEntity() {
        // für JPA
    }

    public ChatMessageEntity(String sender, String recipient, String content, long createdAt) {
        this.sender = sender;
        this.recipient = recipient;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getContent() {
        return content;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
