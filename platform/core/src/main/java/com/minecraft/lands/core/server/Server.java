package com.minecraft.lands.core.server;

import com.minecraft.lands.core.server.payload.ServerPayload;
import com.minecraft.lands.core.server.payload.whitelist.ServerWhitelist;
import com.minecraft.lands.core.server.type.ServerType;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.config.ServerInfo;

import java.util.Objects;
import java.util.function.Consumer;

@Getter
@Setter
public class Server {

    private ServerType type;
    private int id;
    private int port;
    private int slots;
    private int onlinePlayers;
    private int maxPlayers;
    private long lastHeartbeat;
    private ServerPayload payload;
    private transient ServerInfo proxyServer;
    private transient Consumer<Server> refresher;

    public Server() {
        this.payload = new ServerPayload();
        this.lastHeartbeat = System.currentTimeMillis();
    }

    public Server(ServerType type, int id, int port) {
        this.type = type;
        this.id = id;
        this.port = port;
        this.slots = 0;
        this.onlinePlayers = 0;
        this.maxPlayers = 100;
        this.lastHeartbeat = System.currentTimeMillis();
        this.payload = new ServerPayload();
    }

    public String getName() {
        return type == null ? "Unknown" : type.getName();
    }

    public String getNameAndId() {
        return getName() + "-" + id;
    }

    public String getProxyName() {
        return type == null ? String.valueOf(port) : type.name().toLowerCase() + "-" + id;
    }

    public boolean isOnline() {
        return !isDead();
    }

    public boolean isDead() {
        if (type == ServerType.BUNGEE) return false;
        return System.currentTimeMillis() - lastHeartbeat > 30_000L;
    }

    public boolean isFull() {
        return maxPlayers > 0 && onlinePlayers >= maxPlayers;
    }

    public boolean canJoin() {
        return isOnline() && !isFull();
    }

    public void heartbeat() {
        this.lastHeartbeat = System.currentTimeMillis();
    }

    public void bindRefresher(Consumer<Server> refresher) {
        this.refresher = refresher;
    }

    public void refresh() {
        this.lastHeartbeat = System.currentTimeMillis();
        if (refresher != null) refresher.accept(this);
    }

    public ServerPayload getPayload() {
        if (payload == null) payload = new ServerPayload();
        return payload;
    }

    public ServerWhitelist getWhitelist() {
        return getPayload().getWhitelist();
    }

    public void setWhitelist(boolean enabled, java.util.List<?> ignored1, java.util.List<?> ignored2) {
        ServerWhitelist wl = getWhitelist();
        wl.setEnabled(enabled);
        refresh();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Server)) return false;
        Server server = (Server) o;
        return port == server.port && type == server.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, port);
    }

    @Override
    public String toString() {
        return getNameAndId() + "(" + port + ")";
    }
}
