package com.axiom.unrealdtoconsciousnpc.controller;

import com.axiom.unrealdtoconsciousnpc.websockets.dto.GameStateEventType;
import com.axiom.unrealdtoconsciousnpc.websockets.dto.GameStateUpdateDto;
import com.axiom.unrealdtoconsciousnpc.websockets.dto.PlayerDto;
import com.axiom.unrealdtoconsciousnpc.model.Player;
import com.axiom.unrealdtoconsciousnpc.service.PlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping
    public ResponseEntity<PlayerDto> createPlayer(@RequestParam String name) {
        try {
            Player newPlayer = playerService.createPlayer(name);
            return new ResponseEntity<>(new PlayerDto(newPlayer), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlayerDto> getPlayerById(@PathVariable Long id) {
        return playerService.getPlayerById(id)
                .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<PlayerDto> getPlayerByName(@PathVariable String name) {
        return playerService.getPlayerByName(name)
                .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<PlayerDto> getAllPlayers() {
        return playerService.getAllPlayers().stream()
                .map(PlayerDto::new)
                .collect(Collectors.toList());
    }

    // --- Endpoints for Game State and Mechanics Updates ---

    @PutMapping("/{playerId}/state")
    public ResponseEntity<PlayerDto> updatePlayerGameState(
            @PathVariable Long playerId,
            @RequestBody GameStateUpdateDto updateDto) {
        try {
            return playerService.updatePlayerGameState(playerId, updateDto.getGameStateName(), updateDto.getEventType())
                    .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{playerId}/meter")
    public ResponseEntity<PlayerDto> updatePlayerMeter(
            @PathVariable Long playerId,
            @RequestParam String meterName,
            @RequestParam float value,
            @RequestParam(required = false, defaultValue = "ACTIVATED") String eventType) {
        try {
            return playerService.updatePlayerMeter(playerId, meterName, value, Enum.valueOf(GameStateEventType.class, eventType.toUpperCase()))
                    .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{playerId}/rng/{resultType}")
    public ResponseEntity<PlayerDto> applyRNGResult(
            @PathVariable Long playerId,
            @PathVariable String resultType) {
        try {
            return playerService.applyRNGResult(playerId, resultType)
                    .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{playerId}/kill/{killType}")
    public ResponseEntity<PlayerDto> recordKill(
            @PathVariable Long playerId,
            @PathVariable String killType) {
        try {
            return playerService.recordKill(playerId, killType)
                    .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{playerId}/killstreak/reset")
    public ResponseEntity<PlayerDto> resetKillingStreak(@PathVariable Long playerId) {
        return playerService.resetKillingStreak(playerId)
                .map(player -> ResponseEntity.ok(new PlayerDto(player)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlayerDto> updatePlayer(@PathVariable Long id, @RequestBody PlayerDto playerDto) {
        return playerService.getPlayerById(id)
                .map(existingPlayer -> {
                    existingPlayer.setLevel(playerDto.getLevel());
                    existingPlayer.setHealth(playerDto.getHealth());
                    existingPlayer.setMaxHealth(playerDto.getMaxHealth());
                    existingPlayer.setAmmo(playerDto.getAmmo());
                    existingPlayer.setShieldMeter(playerDto.getShieldMeter());
                    existingPlayer.setHyperdriveMeter(playerDto.getHyperdriveMeter());
                    existingPlayer.setOverdriveMeter(playerDto.getOverdriveMeter());
                    existingPlayer.setOmegaDriveMeter(playerDto.getOmegaDriveMeter());
                    existingPlayer.setAirwalkMeter(playerDto.getAirwalkMeter());
                    existingPlayer.setShieldActive(playerDto.isShieldActive());
                    existingPlayer.setCrouching(playerDto.isCrouching());
                    existingPlayer.setAirwalking(playerDto.isAirwalking());
                    existingPlayer.setOverdriving(playerDto.isOverdriving());
                    existingPlayer.setHyperdriving(playerDto.isHyperdriving());
                    existingPlayer.setOmegaDriving(playerDto.isOmegaDriving());
                    existingPlayer.setTotalKills(playerDto.getTotalKills());
                    existingPlayer.setMeleeKills(playerDto.getMeleeKills());
                    existingPlayer.setRangedKills(playerDto.getRangedKills());
                    existingPlayer.setCurrentKillingStreak(playerDto.getCurrentKillingStreak());
                    existingPlayer.setGodRolls(playerDto.getGodRolls());
                    existingPlayer.setAverageRolls(playerDto.getAverageRolls());
                    existingPlayer.setDudRolls(playerDto.getDudRolls());

                    Player updatedPlayer = playerService.updatePlayer(existingPlayer);
                    return ResponseEntity.ok(new PlayerDto(updatedPlayer));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long id) {
        playerService.deletePlayer(id);
        return ResponseEntity.noContent().build();
    }
}