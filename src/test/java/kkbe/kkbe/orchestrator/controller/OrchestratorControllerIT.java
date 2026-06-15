package kkbe.kkbe.orchestrator.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

import com.jayway.jsonpath.JsonPath;

/**
 * Integrationstest der Leitstellen-API: Direktive anlegen, auflisten, einzeln entfernen;
 * Watcher onboarden. Läuft im Profil "test" (Simulation ruht).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrchestratorControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void direktiveAnlegenListenUndEntfernen() throws Exception {
        String body = mockMvc.perform(post("/orchestrator/directive")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"GATHER\",\"points\":[{\"latitude\":53.5,\"longitude\":10.0}],\"watcherIds\":[]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("GATHER"))
                .andReturn().getResponse().getContentAsString();

        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(get("/orchestrator/directives"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='" + id + "')]").exists());

        mockMvc.perform(delete("/orchestrator/directive/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/orchestrator/directives"))
                .andExpect(jsonPath("$[?(@.id=='" + id + "')]").doesNotExist());
    }

    @Test
    void watcherOnboarden() throws Exception {
        mockMvc.perform(post("/orchestrator/watchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"itOnboard\",\"latitude\":53.5,\"longitude\":10.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("itOnboard"));
    }
}
