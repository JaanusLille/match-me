package com.kood.backend.chatConfig;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    // @Override
    // public void registerStompEndpoints(StompEndpointRegistry registry) {
    // registry.addEndpoint("/ws")
    //         .addInterceptors(new JwtHandshakeInterceptor()) 
    //         .setAllowedOrigins("*")
    //         .withSockJS();
    // }

    // @Override
    // public void configureMessageBroker(MessageBrokerRegistry registry) {
    //     registry.enableSimpleBroker("/topic", "/queue"); // For broadcasts and direct messaging
    //     registry.setApplicationDestinationPrefixes("/app"); // Incoming client messages
    //     registry.setUserDestinationPrefix("/user"); // For private messages
    // }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry
            .addEndpoint("/ws")
            .setAllowedOriginPatterns("*") //  Allows all origins (e.g., http://localhost:5173)
            .withSockJS(); // Only if using SockJS fallback
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/queue", "/topic");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

}