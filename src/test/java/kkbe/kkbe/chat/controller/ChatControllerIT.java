package kkbe.kkbe.chat.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integrationstest des Chats: senden (201) und Verlauf abrufen.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChatControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void sendenUndVerlaufAbrufen() throws Exception {
        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"from\":\"orch-1\",\"to\":\"itC9\",\"text\":\"Hallo Helfer\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.from").value("orch-1"))
                .andExpect(jsonPath("$.to").value("itC9"))
                .andExpect(jsonPath("$.text").value("Hallo Helfer"));

        mockMvc.perform(get("/chat").param("a", "orch-1").param("b", "itC9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Hallo Helfer"));
    }
}
