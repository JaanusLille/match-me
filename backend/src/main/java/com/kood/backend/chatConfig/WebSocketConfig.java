package com.kood.backend.chatConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Autowired
    private UniqueUserConnectionInterceptor uniqueUserConnectionInterceptor;

    @Autowired(required = false)
    private HandshakeInterceptor jwtHandshakeInterceptor;

    // @Autowired
    // private RateLimitingChannelInterceptor rateLimitingChannelInterceptor;

    WebSocketConfig(UniqueUserConnectionInterceptor uniqueUserConnectionInterceptor) {
        this.uniqueUserConnectionInterceptor = uniqueUserConnectionInterceptor;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/queue", "/topic");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        var endpoint = registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new UserHandshakeHandler());

        if (jwtHandshakeInterceptor != null) {
            endpoint.addInterceptors(jwtHandshakeInterceptor);
        }

    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(uniqueUserConnectionInterceptor);
    }

}
