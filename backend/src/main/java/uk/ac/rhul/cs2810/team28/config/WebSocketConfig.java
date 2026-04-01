package uk.ac.rhul.cs2810.team28.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration for WebSocket.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    /**
     * Configures the message broker.
     * 
     * @param config The message broker configuration.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue"); // for broadcasting and user queue messages
        config.setApplicationDestinationPrefixes("/app"); // for messages sent from client
        config.setUserDestinationPrefix("/user");
    }

    /**
     * Registers the STOMP endpoints.
     * 
     * @param registry The STOMP endpoint registry.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("http://localhost:5173") // Vite dev server
                .setAllowedOrigins("http://localhost:5173") // optional, just to be safe
                .withSockJS();
    }

}
