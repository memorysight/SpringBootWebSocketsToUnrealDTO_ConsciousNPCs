package com.axiom.unrealdtoconsciousnpc.service;

import com.axiom.unrealdtoconsciousnpc.websockets.dto.GameStateEventType;
import com.axiom.unrealdtoconsciousnpc.websockets.dto.GameStateName;
import com.axiom.unrealdtoconsciousnpc.model.Player;
import com.axiom.unrealdtoconsciousnpc.repository.PlayerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    @Autowired
    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public Player createPlayer(String name) {
        if (playerRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Player with name '" + name + "' already exists.");
        }
        Player newPlayer = new Player(name);
        return playerRepository.save(newPlayer);
    }

    public Optional<Player> getPlayerById(Long id) {
        return playerRepository.findById(id);
    }

    public Optional<Player> getPlayerByName(String name) {
        return playerRepository.findByName(name);
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @Transactional
    public Player updatePlayer(Player player) {
        if (player.getId() == null || !playerRepository.existsById(player.getId())) {
            throw new IllegalArgumentException("Player with ID " + player.getId() + " not found or ID is null.");
        }
        return playerRepository.save(player);
    }

    @Transactional
    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }

    /**
     * Updates specific MVS-related state for a player based on GameStateName and GameStateEventType.
     * This is crucial for integrating with your Unreal DTOs.
     */
    @Transactional
    public Optional<Player> updatePlayerGameState(Long playerId, GameStateName gameStateName, GameStateEventType eventType) {
        return playerRepository.findById(playerId).map(player -> {
            boolean activate = eventType == GameStateEventType.ACTIVATED;

            switch (gameStateName) {
                case SHIELD:
                    player.setShieldActive(activate);
                    if (!activate) player.setShieldMeter(0.0f); // Reset meter on deactivation
                    break;
                case CROUCH:
                    player.setCrouching(activate);
                    break;
                case AIRWALK:
                    player.setAirwalking(activate);
                    if (!activate) player.setAirwalkMeter(0.0f); // Reset meter on deactivation
                    break;
                case OVERDRIVE:
                    player.setOverdriving(activate);
                    if (!activate) player.setOverdriveMeter(0.0f);
                    break;
                case HYPERDRIVE:
                    player.setHyperdriving(activate);
                    if (!activate) player.setHyperdriveMeter(0.0f);
                    break;
                case OMEGA_DRIVE: // New state
                    player.setOmegaDriving(activate);
                    if (!activate) player.setOmegaDriveMeter(0.0f);
                    break;
                // For abilities like EVENT_HORIZON or SHIELD_BURST, you might not track
                // an `isActive` boolean directly on the player, but rather trigger
                // a modification to a meter or an RNG roll.
                // We'll handle RNG rolls in a separate `applyRNGResult` method below.
                default:
                    throw new IllegalArgumentException("Unknown or unsupported game state name for direct activation: " + gameStateName);
            }
            return playerRepository.save(player);
        });
    }

    /**
     * Updates a specific meter for a player.
     * @param playerId The ID of the player.
     * @param meterName The name of the meter (e.g., "SHIELD_METER", "AIRWALK_METER").
     * @param value The value to set the meter to (or add/subtract, based on eventType).
     * @param eventType Could be ACTIVATED (set), UPDATED (add/subtract), etc.
     * @return Optional of the updated Player.
     */
    @Transactional
    public Optional<Player> updatePlayerMeter(Long playerId, String meterName, float value, GameStateEventType eventType) {
        return playerRepository.findById(playerId).map(player -> {
            float currentValue = 0.0f;
            switch (meterName.toUpperCase()) {
                case "AMMO": player.setAmmo((int)value); break; // Ammo is int
                case "SHIELD_METER": player.setShieldMeter(value); break;
                case "HYPERDRIVE_METER": player.setHyperdriveMeter(value); break;
                case "OVERDRIVE_METER": player.setOverdriveMeter(value); break;
                case "OMEGA_DRIVE_METER": player.setOmegaDriveMeter(value); break;
                case "AIRWALK_METER": player.setAirwalkMeter(value); break;
                default: throw new IllegalArgumentException("Unknown meter name: " + meterName);
            }
            // You could add logic here for INCREMENT/DECREMENT based on eventType if 'value' is a delta
            return playerRepository.save(player);
        });
    }

    /**
     * Applies an RNG roll result to a player's global RNG stats.
     * @param playerId The ID of the player.
     * @param resultType The type of RNG result (GOD, AVERAGE, DUD).
     * @return Optional of the updated Player.
     */
    @Transactional
    public Optional<Player> applyRNGResult(Long playerId, String resultType) {
        return playerRepository.findById(playerId).map(player -> {
            switch (resultType.toUpperCase()) {
                case "GOD": player.setGodRolls(player.getGodRolls() + 1); break;
                case "AVERAGE": player.setAverageRolls(player.getAverageRolls() + 1); break;
                case "DUD": player.setDudRolls(player.getDudRolls() + 1); break;
                default: throw new IllegalArgumentException("Unknown RNG result type: " + resultType);
            }
            return playerRepository.save(player);
        });
    }

    /**
     * Updates player kill counts and current killing streak.
     * @param playerId The ID of the player.
     * @param killType "MELEE" or "RANGED"
     * @return Optional of the updated Player.
     */
    @Transactional
    public Optional<Player> recordKill(Long playerId, String killType) {
        return playerRepository.findById(playerId).map(player -> {
            player.setTotalKills(player.getTotalKills() + 1);
            player.setCurrentKillingStreak(player.getCurrentKillingStreak() + 1);

            switch (killType.toUpperCase()) {
                case "MELEE": player.setMeleeKills(player.getMeleeKills() + 1); break;
                case "RANGED": player.setRangedKills(player.getRangedKills() + 1); break;
                default: throw new IllegalArgumentException("Unknown kill type: " + killType);
            }

            // Logic to check for Overdrive/Hyperdrive activation can be here
            // or in MVSQ/Unreal that then triggers a gameState update
            return playerRepository.save(player);
        });
    }

    @Transactional
    public Optional<Player> resetKillingStreak(Long playerId) {
        return playerRepository.findById(playerId).map(player -> {
            player.setCurrentKillingStreak(0);
            return playerRepository.save(player);
        });
    }

    // You can add more specific update methods here for health, ammo, etc.
    @Transactional
    public Optional<Player> updateHealth(Long playerId, int delta) {
        return playerRepository.findById(playerId).map(player -> {
            player.setHealth(Math.max(0, Math.min(player.getMaxHealth(), player.getHealth() + delta)));
            return playerRepository.save(player);
        });
    }
}
