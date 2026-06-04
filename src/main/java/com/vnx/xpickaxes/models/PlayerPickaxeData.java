package com.vnx.xpickaxes.models;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


public class PlayerPickaxeData {

    private final UUID playerId;
    private boolean areaMiningEnabled;
    private int customAreaSize; // -1 = use pickaxe default
    private final Set<PickaxeEffect> disabledEffects;

    public PlayerPickaxeData(UUID playerId) {
        this.playerId = playerId;
        this.areaMiningEnabled = true;
        this.customAreaSize = -1;
        this.disabledEffects = new HashSet<>();
    }

    public UUID getPlayerId() { return playerId; }

    public boolean isAreaMiningEnabled() { return areaMiningEnabled; }
    public void setAreaMiningEnabled(boolean enabled) { this.areaMiningEnabled = enabled; }

    public int getCustomAreaSize() { return customAreaSize; }
    public void setCustomAreaSize(int size) { this.customAreaSize = size; }

    public boolean isEffectDisabled(PickaxeEffect effect) {
        return disabledEffects.contains(effect);
    }

    public void toggleEffect(PickaxeEffect effect) {
        if (disabledEffects.contains(effect)) {
            disabledEffects.remove(effect);
        } else {
            disabledEffects.add(effect);
        }
    }

    public Set<PickaxeEffect> getDisabledEffects() { return disabledEffects; }
}
