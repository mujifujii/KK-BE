package kkbe.kkbe.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ChatServiceTest {

    private ChatService newService() {
        return new ChatService(new InMemoryChatRepository());
    }

    @Test
    void sendVergibtIdUndZeitstempel() {
        ChatService chat = newService();

        ChatMessage saved = chat.send("orch-1", "c3", "  Bitte zu w42  ");

        assertThat(saved.id()).isNotBlank();
        assertThat(saved.timestamp()).isPositive();
        assertThat(saved.text()).isEqualTo("Bitte zu w42"); // getrimmt
        assertThat(saved.from()).isEqualTo("orch-1");
        assertThat(saved.to()).isEqualTo("c3");
    }

    @Test
    void konversationIstSymmetrischUndSortiert() {
        ChatService chat = newService();

        chat.send("orch-1", "c3", "erste");
        chat.send("c3", "orch-1", "zweite");

        assertThat(chat.conversation("orch-1", "c3")).hasSize(2);
        assertThat(chat.conversation("c3", "orch-1")).hasSize(2); // beide Richtungen
    }

    @Test
    void fremdeKonversationBleibtGetrennt() {
        ChatService chat = newService();

        chat.send("orch-1", "c3", "an c3");
        chat.send("c1", "w5", "an w5");

        assertThat(chat.conversation("orch-1", "c3")).hasSize(1);
        assertThat(chat.conversation("c1", "w5")).hasSize(1);
    }

    @Test
    void leererTextWirdAbgelehnt() {
        ChatService chat = newService();

        assertThatThrownBy(() -> chat.send("orch-1", "c3", "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
