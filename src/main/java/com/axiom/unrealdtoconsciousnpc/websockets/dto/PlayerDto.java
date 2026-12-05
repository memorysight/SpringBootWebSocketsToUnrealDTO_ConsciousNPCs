package com.axiom.unrealdtoconsciousnpc.websockets.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerDto {
    private Long id;
    private String name;
    private int level;
    private int health;
    private int maxHealth;

    // Game-specific Meters/Resources
    private int ammo;
    private float shieldMeter;
    private float hyperdriveMeter;
    private float overdriveMeter;
    private float omegaDriveMeter;
    private float airwalkMeter;

    // MVS States
    private boolean isShieldActive;
    private boolean isCrouching;
    private boolean isAirwalking;
    private boolean isOverdriving;
    private boolean isHyperdriving;
    private boolean isOmegaDriving;

    // Killing Streak / Combat Stats
    private int totalKills;
    private int meleeKills;
    private int rangedKills;
    private int currentKillingStreak;

    // RNG Tracking
    private long godRolls;
    private long averageRolls;
    private long dudRolls;

    public PlayerDto(com.axiom.unrealdtoconsciousnpc.model.Player player) {
        this.id = player.getId();
        this.name = player.getName();
        this.level = player.getLevel();
        this.health = player.getHealth();
        this.maxHealth = player.getMaxHealth();

        this.ammo = player.getAmmo();
        this.shieldMeter = player.getShieldMeter();
        this.hyperdriveMeter = player.getHyperdriveMeter();
        this.overdriveMeter = player.getOverdriveMeter();
        this.omegaDriveMeter = player.getOmegaDriveMeter();
        this.airwalkMeter = player.getAirwalkMeter();

        this.isShieldActive = player.isShieldActive();
        this.isCrouching = player.isCrouching();
        this.isAirwalking = player.isAirwalking();
        this.isOverdriving = player.isOverdriving();
        this.isHyperdriving = player.isHyperdriving();
        this.isOmegaDriving = player.isOmegaDriving();

        this.totalKills = player.getTotalKills();
        this.meleeKills = player.getMeleeKills();
        this.rangedKills = player.getRangedKills();
        this.currentKillingStreak = player.getCurrentKillingStreak();

        this.godRolls = player.getGodRolls();
        this.averageRolls = player.getAverageRolls();
        this.dudRolls = player.getDudRolls();
    }
}

