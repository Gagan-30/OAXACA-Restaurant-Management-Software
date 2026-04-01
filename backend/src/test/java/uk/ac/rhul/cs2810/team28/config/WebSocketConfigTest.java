package uk.ac.rhul.cs2810.team28.config;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.StompWebSocketEndpointRegistration;
import org.springframework.web.socket.config.annotation.SockJsServiceRegistration;

class WebSocketConfigTest {

    @Test
    void testConfigureMessageBroker() {
        WebSocketConfig webSocketConfig = new WebSocketConfig();
        MessageBrokerRegistry config = mock(MessageBrokerRegistry.class);

        webSocketConfig.configureMessageBroker(config);

        verify(config).enableSimpleBroker("/topic", "/queue");
        verify(config).setApplicationDestinationPrefixes("/app");
        verify(config).setUserDestinationPrefix("/user");
    }

    @Test
    void testRegisterStompEndpoints() {
        WebSocketConfig webSocketConfig = new WebSocketConfig();
        StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
        StompWebSocketEndpointRegistration registration = mock(StompWebSocketEndpointRegistration.class);
        SockJsServiceRegistration sockJsRegistration = mock(SockJsServiceRegistration.class);

        when(registry.addEndpoint("/ws")).thenReturn(registration);
        when(registration.setAllowedOriginPatterns(any())).thenReturn(registration);
        when(registration.setAllowedOrigins(any())).thenReturn(registration);
        when(registration.withSockJS()).thenReturn(sockJsRegistration);

        webSocketConfig.registerStompEndpoints(registry);

        verify(registry).addEndpoint("/ws");
        verify(registration).setAllowedOriginPatterns("http://localhost:5173");
        verify(registration).setAllowedOrigins("http://localhost:5173");
        verify(registration).withSockJS();
    }
}
