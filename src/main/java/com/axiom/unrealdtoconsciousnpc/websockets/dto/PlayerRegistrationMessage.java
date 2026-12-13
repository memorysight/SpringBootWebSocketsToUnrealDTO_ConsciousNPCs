package com.axiom.unrealdtoconsciousnpc.websockets.dto;

import lombok.Data;

@Data
public class PlayerRegistrationMessage {

    private String playerId;

    private String eventType;

    private String message;
}
