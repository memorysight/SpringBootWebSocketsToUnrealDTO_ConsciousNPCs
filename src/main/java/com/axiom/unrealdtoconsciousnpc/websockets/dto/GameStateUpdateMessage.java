
package com.axiom.unrealdtoconsciousnpc.websockets.dto;

import lombok.Data;

@Data
public class GameStateUpdateMessage {

    private String playerId;

    private GameStateEventType eventType;

    private GameStateName gameStateName;

    private String message;

    // Additional gameplay information
    private Long timestamp;
    private Float duration;
    private Float remainingDuration;
    private Float value;
}
