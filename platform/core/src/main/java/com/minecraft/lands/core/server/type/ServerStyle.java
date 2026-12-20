package com.minecraft.lands.core.server.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ServerStyle {
    HUB("Lobby"),
    BEDWARS("BedWars"),
    DUELS("Duels"),
    AQUATIC("Aquatic"),
    PVP("PvP"),
    AUTH("Auth"),
    PROXY("Proxy");

    private final String name;
}
