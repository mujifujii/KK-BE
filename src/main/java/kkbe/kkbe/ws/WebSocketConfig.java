package kkbe.kkbe.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Registriert den State-WebSocket unter /ws/state für das Frontend.
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final StateWebSocketHandler stateWebSocketHandler;

    public WebSocketConfig(StateWebSocketHandler stateWebSocketHandler) {
        this.stateWebSocketHandler = stateWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(stateWebSocketHandler, "/ws/state")
                .setAllowedOriginPatterns("http://localhost:4200", "https://*.netlify.app");
    }
}
