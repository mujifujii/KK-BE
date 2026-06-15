package kkbe.kkbe.chaperone.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
 * Integrationstest der Helfer-API: alle abrufen, Modus setzen, Einsatzbereich setzen.
 * Nutzt die beim Start angelegten Helfer c1/c2. Läuft im Profil "test".
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChaperoneControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void alleHelferAbrufen() throws Exception {
        mockMvc.perform(get("/chaperones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='c1')]").exists());
    }

    @Test
    void modusSetzen() throws Exception {
        mockMvc.perform(post("/chaperones/c1/mode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"OFF\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/chaperones"))
                .andExpect(jsonPath("$[?(@.id=='c1' && @.mode=='OFF')]").exists());
    }

    @Test
    void bereichSetzenAktiviertAreaModus() throws Exception {
        mockMvc.perform(put("/chaperones/c2/area")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"points\":[{\"latitude\":53.5,\"longitude\":10.0},"
                                + "{\"latitude\":53.6,\"longitude\":10.0},"
                                + "{\"latitude\":53.6,\"longitude\":10.1}]}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/chaperones"))
                .andExpect(jsonPath("$[?(@.id=='c2' && @.mode=='AREA')]").exists());
    }
}
