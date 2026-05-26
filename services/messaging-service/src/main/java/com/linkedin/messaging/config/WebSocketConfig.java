package com.linkedin.messaging.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Enforce application prefixes for incoming payloads
        registry.setApplicationDestinationPrefixes("/app");
        
        // Simple internal broker. For production clustering, this can connect to RabbitMQ broker
        registry.enableSimpleBroker("/queue", "/topic");
        
        // Prefix used for target user specific subscriptions (e.g. /user/queue/messages)
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Core WebSocket registration endpoint
        registry.addEndpoint("/ws/messaging")
                .setAllowedOriginPatterns("*")
                .withSockJS();
        
        registry.addEndpoint("/ws/messaging")
                .setAllowedOriginPatterns("*");
    }
}
