package com.axiom.unrealdtoconsciousnpc.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "players")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private int level = 1;
    private int health = 100;
    private int maxHealth = 100;

    // --- Game-specific Meters/Resources ---
    private int ammo = 50; // Current ammunition
    private float shieldMeter = 0.0f; // Could be a charge, percentage, or specific value
    private float hyperdriveMeter = 0.0f;
    private float overdriveMeter = 0.0f;
    private float omegaDriveMeter = 0.0f;
    private float airwalkMeter = 0.0f; // Represents duration or available "thrusts"

    // --- MVS Component States (Booleans for simplicity) ---
    private boolean isShieldActive = false;
    private boolean isCrouching = false;
    private boolean isAirwalking = false; // Whether Airwalk ability is currently active
    private boolean isOverdriving = false; // "Melee Killing Streak" state
    private boolean isHyperdriving = false; // "Ranged Killing Streak" state
    private boolean isOmegaDriving = false; // Assuming OmegaDrive is a similar state

    // --- Killing Streak / Combat Stats ---
    private int totalKills = 0;
    private int meleeKills = 0;
    private int rangedKills = 0;
    private int currentKillingStreak = 0; // For triggering Overdrive/Hyperdrive

    // --- RNG Tracking (Global counts for now, can be specific if needed) ---
    private long godRolls = 0;
    private long averageRolls = 0;
    private long dudRolls = 0;

    // --- Constructor for new players ---
    public Player(String name) {
        this.name = name;
        // All other fields will take their default values as initialized above
    }
}

