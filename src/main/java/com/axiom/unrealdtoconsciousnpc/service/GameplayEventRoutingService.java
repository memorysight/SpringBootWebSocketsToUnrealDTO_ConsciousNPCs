package com.axiom.unrealdtoconsciousnpc.service;

import com.axiom.unrealdtoconsciousnpc.model.Player;
import com.axiom.unrealdtoconsciousnpc.websockets.dto.GameStateUpdateMessage;
import com.axiom.unrealdtoconsciousnpc.websockets.dto.PlayerRegistrationMessage;
//new 12 13
import com.axiom.unrealdtoconsciousnpc.websockets.dto.RawGameWebSocketEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GameplayEventRoutingService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    GameplayEventRoutingService.class);

    private final PlayerService playerService;
    private final ObjectMapper objectMapper;

    public GameplayEventRoutingService(
            PlayerService playerService,
            ObjectMapper objectMapper) {

        this.playerService = playerService;
        this.objectMapper = objectMapper;

        // New 12_13 - Connect routing service to WebSocket endpoint
        RawGameWebSocketEndpoint.setGameplayEventRoutingService(this);

        logger.info("LFS GameplayEvent Routing Service ONLINE");
    }

    public boolean routeIncomingGameplayEvent(
            String rawMessage) {

        JsonNode jsonNode =
                objectMapper.readTree(rawMessage);

        if (jsonNode == null || !jsonNode.isObject()) {
            throw new IllegalArgumentException(
                    "Expected a JSON object");
        }

        String eventType = jsonNode
                .path("eventType")
                .asText("");

        switch (eventType) {

            case "PLAYER_REGISTERED":

                PlayerRegistrationMessage registration =
                        objectMapper.treeToValue(
                                jsonNode,
                                PlayerRegistrationMessage.class);

                findOrRegisterPlayer(
                        registration.getPlayerId());

                // Registration does not require Anna dialogue
                return false;

            case "ACTIVATED":
            case "DEACTIVATED":

                GameStateUpdateMessage gameplayEvent =
                        objectMapper.treeToValue(
                                jsonNode,
                                GameStateUpdateMessage.class);

                if (gameplayEvent.getGameStateName() == null
                        || gameplayEvent.getEventType() == null) {

                    throw new IllegalArgumentException(
                            "Missing gameplay state or event type");
                }

                // Preserve our original H-key test temporarily
                if (gameplayEvent.getPlayerId() == null
                        || gameplayEvent.getPlayerId().isBlank()) {

                    logger.warn(
                            "Legacy gameplay event received "
                                    + "without playerId. "
                                    + "Skipping persistence.");

                    return true;
                }

                updatePlayerGameplayState(gameplayEvent);

                // Allow Anna to respond
                return true;

            default:

                throw new IllegalArgumentException(
                        "Unsupported event type: " + eventType);
        }
    }

    public synchronized Player findOrRegisterPlayer(
            String playerId) {

        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Player ID cannot be empty");
        }

        String normalizedPlayerId = playerId.trim();

        return playerService
                .getPlayerByName(normalizedPlayerId)
                .orElseGet(() -> {

                    Player newPlayer =
                            playerService.createPlayer(
                                    normalizedPlayerId);

                    logger.info(
                            "LGS PLAYER REGISTERED: {} | DB ID: {}",
                            newPlayer.getName(),
                            newPlayer.getId());

                    return newPlayer;
                });
    }

    private void updatePlayerGameplayState(
            GameStateUpdateMessage gameplayEvent) {

        Player player = findOrRegisterPlayer(
                gameplayEvent.getPlayerId());

        playerService.updatePlayerGameState(
                player.getId(),
                gameplayEvent.getGameStateName(),
                gameplayEvent.getEventType()
        ).orElseThrow(() ->
                new IllegalStateException(
                        "Unable to update player gameplay state"));

        logger.info(
                "LGS PLAYER STATE UPDATED: {} | {} | {}",
                player.getName(),
                gameplayEvent.getGameStateName(),
                gameplayEvent.getEventType());
    }
}