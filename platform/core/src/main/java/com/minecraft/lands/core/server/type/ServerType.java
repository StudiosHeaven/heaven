package com.minecraft.lands.core.server.type;

import com.minecraft.lands.core.server.flag.ServerFlag;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum ServerType {

    HUB("Lobby", ServerStyle.HUB, false, true, EnumSet.noneOf(ServerFlag.class)),
    HUB_BEDWARS("Lobby BedWars", ServerStyle.BEDWARS, false, true, EnumSet.noneOf(ServerFlag.class)),
    HUB_DUELS("Lobby Duels", ServerStyle.DUELS, false, true, EnumSet.noneOf(ServerFlag.class)),
    HUB_AQUATIC("Lobby Aquatic", ServerStyle.AQUATIC, false, true, EnumSet.noneOf(ServerFlag.class)),
    HUB_PVP("Lobby PvP", ServerStyle.PVP, false, true, EnumSet.noneOf(ServerFlag.class)),
    BEDWARS("BedWars", ServerStyle.BEDWARS, true, false, EnumSet.of(ServerFlag.RECONNECT)),
    DUELS("Duels", ServerStyle.DUELS, true, false, EnumSet.of(ServerFlag.RECONNECT)),
    AQUATIC("Aquatic", ServerStyle.AQUATIC, true, false, EnumSet.of(ServerFlag.RECONNECT)),
    PVP("PvP", ServerStyle.PVP, true, false, EnumSet.of(ServerFlag.RECONNECT)),
    AUTH("Autenticação", ServerStyle.AUTH, false, false, EnumSet.noneOf(ServerFlag.class)),
    BUNGEE("Proxy", ServerStyle.PROXY, false, false, EnumSet.noneOf(ServerFlag.class));

    private final String name;
    private final ServerStyle style;
    private final boolean arcade;
    private final boolean lobby;
    private final Set<ServerFlag> flags;

    public boolean isArcade() {
        return arcade;
    }

    public boolean isLobby() {
        return lobby;
    }

    public ServerType getServerLobby() {
        switch (this) {
            case BEDWARS:
                return HUB_BEDWARS;
            case DUELS:
                return HUB_DUELS;
            case AQUATIC:
                return HUB_AQUATIC;
            case PVP:
                return HUB_PVP;
            case HUB_BEDWARS:
            case HUB_DUELS:
            case HUB_AQUATIC:
            case HUB_PVP:
                return HUB;
            case HUB:
            default:
                return null;
        }
    }

    public ServerType getRealServerOfLobby() {
        switch (this) {
            case HUB_BEDWARS:
            case BEDWARS:
                return BEDWARS;
            case HUB_DUELS:
            case DUELS:
                return DUELS;
            case HUB_AQUATIC:
            case AQUATIC:
                return AQUATIC;
            case HUB_PVP:
            case PVP:
                return PVP;
            case HUB:
                return HUB;
            default:
                return this.isArcade() ? this : null;
        }
    }

    public String getIconId() {
        switch (this) {
            case BEDWARS:
            case HUB_BEDWARS:
                return "BED";
            case DUELS:
            case HUB_DUELS:
                return "DIAMOND_SWORD";
            case AQUATIC:
            case HUB_AQUATIC:
                return "WATER_BUCKET";
            case PVP:
            case HUB_PVP:
                return "IRON_SWORD";
            case AUTH:
                return "BARRIER";
            case HUB:
                return "NETHER_STAR";
            default:
                return "NETHER_STAR";
        }
    }

    public boolean hasFlag(ServerFlag flag) {
        return flags != null && flags.contains(flag);
    }

    public Set<ServerFlag> getFlags() {
        return flags == null ? Collections.<ServerFlag>emptySet() : Collections.unmodifiableSet(flags);
    }

    public static ServerType of(String name) {
        if (name == null) return null;
        for (ServerType type : values()) {
            if (type.name().equalsIgnoreCase(name) || type.getName().equalsIgnoreCase(name)) return type;
        }
        return null;
    }

    public boolean isShown() {
        return this != BUNGEE && this != AUTH;
    }

    public static List<ServerType> list() {
        return Arrays.asList(values());
    }

    public static List<ServerType> list(Predicate<ServerType> predicate) {
        return Arrays.stream(values()).filter(predicate).collect(Collectors.toList());
    }

    public static List<ServerType> arcades() {
        return list(ServerType::isArcade);
    }
}
