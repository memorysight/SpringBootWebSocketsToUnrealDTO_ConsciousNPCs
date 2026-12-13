package com.axiom.unrealdtoconsciousnpc.websockets.dto;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import com.axiom.unrealdtoconsciousnpc.websockets.agent.AnnaAgentService;
//new 12_13
import com.axiom.unrealdtoconsciousnpc.service.GameplayEventRoutingService;

import java.io.IOException;

// Unreal will connect to ws://localhost:8050/ws
@Component
@ServerEndpoint("/ws")


public class RawGameWebSocketEndpoint {

    // New 12_13 - Gameplay persistence routing
    private static GameplayEventRoutingService gameplayEventRoutingService;

    public static void setGameplayEventRoutingService(
            GameplayEventRoutingService service) {

        gameplayEventRoutingService = service;
    }

    private static AnnaAgentService annaAgentService;

    public static void setAnnaAgentService(AnnaAgentService service) {
        annaAgentService = service;
    }

    private static final Logger logger = LoggerFactory.getLogger(RawGameWebSocketEndpoint.class);

    @OnOpen
    public void onOpen(Session session) {
        logger.info(
                "RAW WS: Connection opened for session: {}",
                session.getId()
        );
    }


    @OnMessage
    public void onMessage(String message, Session session) {

        logger.info(
                "RAW WS: Received message from session {}: {}",
                session.getId(),
                message);

        try {

            if (gameplayEventRoutingService == null) {
                logger.error("GameplayEventRoutingService is unavailable");
                return;
            }

            // New 12_13 - Route gameplay event before invoking Anna
            boolean shouldAnnaRespond =
                    gameplayEventRoutingService
                            .routeIncomingGameplayEvent(message);

            if (!shouldAnnaRespond) {

                logger.info(
                        "Gameplay event processed without Anna dialogue");

                return;
            }

            // Preserve existing Anna response functionality
            String annaResponse =
                    annaAgentService.generateResponse(message);

            logger.info("ANNA AGENT RESPONSE: {}", annaResponse);

            session.getBasicRemote().sendText(annaResponse);

            logger.info(
                    "RAW WS: Sent message back to Unreal: {}",
                    annaResponse);

        } catch (Exception e) {

            logger.error(
                    "Error processing gameplay event from session {}",
                    session.getId(),
                    e);
        }
    }

    @OnClose
    public void onClose(Session session) {
        logger.info("RAW WS: Connection closed for session: {}", session.getId());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        logger.error("RAW WS: Error for session {}: {}", session.getId(), error.getMessage());
        error.printStackTrace(); // Log the full stack trace for debugging
    }

    public RawGameWebSocketEndpoint() {
        System.out.println("RawGameWebSocketEndpoint Fn Created!!");
    }


}


