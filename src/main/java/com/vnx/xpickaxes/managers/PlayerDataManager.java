package com.vnx.xpickaxes.managers;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.models.PlayerPickaxeData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class PlayerDataManager {

    private final XPickaxes plugin;
    private final Map<UUID, PlayerPickaxeData> dataMap = new HashMap<>();

    public PlayerDataManager(XPickaxes plugin) {
        this.plugin = plugin;
    }

    public PlayerPickaxeData getData(UUID playerId) {
        return dataMap.computeIfAbsent(playerId, PlayerPickaxeData::new);
    }

    public void saveAll() {
        dataMap.clear();
    }

    public void remove(UUID playerId) {
        dataMap.remove(playerId);
    }
}
