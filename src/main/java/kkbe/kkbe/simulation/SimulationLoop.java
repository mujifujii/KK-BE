package kkbe.kkbe.simulation;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import kkbe.kkbe.chaperone.ChaperoneSimulator;
import kkbe.kkbe.chaperone.HelpLog;
import kkbe.kkbe.chaperone.service.ChaperoneService;
import kkbe.kkbe.chat.ChatService;
import kkbe.kkbe.directive.DirectiveService;
import kkbe.kkbe.watcher.service.WatcherService;
import kkbe.kkbe.ws.StateSnapshot;
import kkbe.kkbe.ws.StateWebSocketHandler;

/**
 * Zentrale Echtzeit-Schleife: bewegt jede Runde Watcher + Chaperone und pusht
 * den neuen Zustand per WebSocket. 300 ms -> flüssige Bewegung.
 */
@Component
@Profile("!test") // im Test-Profil ruht die Simulation -> deterministische Integrationstests
public class SimulationLoop {

    private final WatcherSimulator watcherSimulator;
    private final ChaperoneSimulator chaperoneSimulator;
    private final WatcherService watcherService;
    private final ChaperoneService chaperoneService;
    private final DirectiveService directiveService;
    private final HelpLog helpLog;
    private final ChatService chatService;
    private final StateWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

    public SimulationLoop(WatcherSimulator watcherSimulator,
                          ChaperoneSimulator chaperoneSimulator,
                          WatcherService watcherService,
                          ChaperoneService chaperoneService,
                          DirectiveService directiveService,
                          HelpLog helpLog,
                          ChatService chatService,
                          StateWebSocketHandler webSocketHandler,
                          ObjectMapper objectMapper) {
        this.watcherSimulator = watcherSimulator;
        this.chaperoneSimulator = chaperoneSimulator;
        this.watcherService = watcherService;
        this.chaperoneService = chaperoneService;
        this.directiveService = directiveService;
        this.helpLog = helpLog;
        this.chatService = chatService;
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedRate = 300)
    public void tick() {
        watcherSimulator.tick();
        chaperoneSimulator.tick();
        broadcast();
    }

    private void broadcast() {
        StateSnapshot snapshot = new StateSnapshot(
                watcherService.getAllWatchers(),
                chaperoneService.getAll(),
                directiveService.getActive(),
                helpLog.recent(15),
                chatService.recent(50));
        try {
            webSocketHandler.broadcast(objectMapper.writeValueAsString(snapshot));
        } catch (JacksonException e) {
            // im Demo-Kontext ignorieren
        }
    }
}
