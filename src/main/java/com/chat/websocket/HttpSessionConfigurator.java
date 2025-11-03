package com.chat.websocket;

import javax.servlet.http.HttpSession;
import javax.websocket.HandshakeResponse;
import javax.websocket.server.HandshakeRequest;
import javax.websocket.server.ServerEndpointConfig;

/**
 * Captures the HttpSession and exposes it to endpoint via UserProperties.
 */
public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {
    public static final String HTTP_SESSION = "HTTP_SESSION";

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
        Object httpSession = request.getHttpSession();
        if (httpSession instanceof HttpSession) {
            config.getUserProperties().put(HTTP_SESSION, httpSession);
        }
    }
}

