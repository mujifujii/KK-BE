package kkbe.kkbe.watcher.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
 * Integrationstest: echte HTTP-Anfragen durchlaufen Controller -> Service -> Speicher,
 * inkl. JSON-(De)Serialisierung. Läuft im Profil "test" (Simulation ruht).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WatcherControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void anlegenUndPerIdAbrufen() throws Exception {
        mockMvc.perform(post("/watchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"itCreate\",\"latitude\":53.5,\"longitude\":10.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("itCreate"))
                .andExpect(jsonPath("$.status").value("OK"));

        mockMvc.perform(get("/watchers/itCreate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("itCreate"));
    }

    @Test
    void unbekannterWatcherGibt404() throws Exception {
        mockMvc.perform(get("/watchers/gibtsnicht"))
                .andExpect(status().isNotFound());
    }

    @Test
    void positionAktualisieren() throws Exception {
        mockMvc.perform(post("/watchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"itLoc\",\"latitude\":53.0,\"longitude\":9.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/watchers/itLoc/location")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"latitude\":54.0,\"longitude\":11.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.latitude").value(54.0))
                .andExpect(jsonPath("$.location.longitude").value(11.0));
    }

    @Test
    void statusMelden() throws Exception {
        mockMvc.perform(post("/watchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"itStatus\",\"latitude\":53.0,\"longitude\":9.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/watchers/itStatus/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"EMERGENCY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EMERGENCY"));
    }

    @Test
    void steuerungUebernehmen() throws Exception {
        mockMvc.perform(post("/watchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"itCtrl\",\"latitude\":53.0,\"longitude\":9.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/watchers/itCtrl/control")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"controlled\":true}"))
                .andExpect(status().isOk());
    }
}
