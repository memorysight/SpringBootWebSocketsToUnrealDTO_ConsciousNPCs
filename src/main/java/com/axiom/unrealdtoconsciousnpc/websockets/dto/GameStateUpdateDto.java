package com.axiom.unrealdtoconsciousnpc.websockets.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// DTO for receiving game state updates from Unreal via REST
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameStateUpdateDto {
    private GameStateName gameStateName; // Using the enum now
    private GameStateEventType eventType; // Using the enum now
    private String message;
}
