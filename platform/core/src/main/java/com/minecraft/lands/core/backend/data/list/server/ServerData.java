package com.minecraft.lands.core.backend.data.list.server;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.server.Server;
import com.minecraft.lands.core.server.type.ServerType;
import com.minecraft.lands.core.util.list.JsonUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ServerData {

    protected final String SERVER_KEY = "servers:";
    protected RedisDatabase redis;
    protected Server local;

    public ServerData() {
    }

    public ServerData(RedisDatabase redis) {
        this.redis = redis;
    }

    protected RedisDatabase redis() {
        if (redis != null) return redis;
        return Lands.getRedis();
    }

    public synchronized Server local() {
        ServerType type = Lands.getServerType();
        int port = resolveLocalPort();
        if (local != null) {
            if ((type != null && local.getType() != type) || (local.getPort() != port && port > 0)) {
                try { delete(local); } catch (Exception ignored) {}
                local = null;
            } else {
                return local;
            }
        }
        int id = resolveLocalId(type, port);
        local = new Server(type, id, port);
        bind(local);
        return local;
    }

    protected int resolveLocalPort() {
        try {
            Class<?> bukkit = Class.forName("org.bukkit.Bukkit");
            Object server = bukkit.getMethod("getServer").invoke(null);
            Object port = server.getClass().getMethod("getPort").invoke(server);
            if (port instanceof Integer) return (Integer) port;
        } catch (Throwable ignored) {
        }
        return 25565;
    }

    protected int resolveLocalId(ServerType type, int port) {
        if (port > 25500 && port < 25600) return port - 25500;
        if (port > 0) return Math.abs(port % 1000);
        return 1;
    }

    public Server start(int maxPlayers) {
        ServerType type = Lands.getServerType();
        int port = resolveLocalPort();
        int id = resolveLocalId(type, port);
        local = new Server(type, id, port);
        local.setMaxPlayers(maxPlayers);
        bind(local);
        save(local);
        return local;
    }

    protected void bind(Server server) {
        if (server == null) return;
        server.bindRefresher(this::save);
        resolveProxy(server);
    }

    protected void resolveProxy(Server server) {
    }

    public void save(Server server) {
        if (server == null || server.getType() == null) return;
        RedisDatabase r = redis();
        if (r == null) return;
        try {
            server.heartbeat();
            r.save(SERVER_KEY + key(server.getType(), server.getPort()), server, 60);
        } catch (Exception e) {
            Lands.getLogger().warning("[ServerData] Falha ao salvar servidor " + server + ": " + e.getMessage());
        }
    }

    public void refresh(Server server) {
        save(server);
    }

    public void heartbeat(Server server) {
        save(server);
    }

    public Server of(int port) {
        for (Server server : list()) {
            if (server != null && server.getPort() == port) {
                bind(server);
                return server;
            }
        }
        return null;
    }

    public Server of(ServerType type) {
        if (type == null) return null;
        List<Server> alive = getServerList(s -> s.getType() == type && !s.isDead());
        List<Server> pick = new ArrayList<>();
        for (Server s : alive) {
            if (s.getPayload() == null || !s.getPayload().getWhitelist().isEnabled()) pick.add(s);
        }
        if (pick.isEmpty()) pick = alive;
        if (pick.isEmpty()) pick = getServerList(s -> s.getType() == type); // last resort: stale
        return pick.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(Server::getOnlinePlayers).thenComparingInt(Server::getId))
                .findFirst()
                .orElse(null);
    }

    public Server getServer(ServerType type) {
        return of(type);
    }

    public Server findByNameAndId(String nameAndId) {
        if (nameAndId == null) return null;
        String raw = nameAndId.trim();
        if (raw.isEmpty()) return null;
        String normalized = raw.replace(' ', '-').toUpperCase();

        try {
            int port = Integer.parseInt(raw);
            return of(port);
        } catch (NumberFormatException ignored) {}

        for (Server server : list()) {
            if (server == null || server.getType() == null) continue;
            String key1 = server.getType().name() + "-" + server.getId();
            String key2 = server.getNameAndId().replace(' ', '-').toUpperCase();
            String key3 = server.getProxyName().toUpperCase();
            if (normalized.equalsIgnoreCase(key1) || normalized.equalsIgnoreCase(key2) || normalized.equalsIgnoreCase(key3)) {
                bind(server);
                return server;
            }
        }

        int idx = normalized.lastIndexOf('-');
        if (idx > 0 && idx < normalized.length() - 1) {
            String typePart = normalized.substring(0, idx);
            String idPart = normalized.substring(idx + 1);
            try {
                int id = Integer.parseInt(idPart);
                for (Server server : list()) {
                    if (server == null || server.getType() == null) continue;
                    if (server.getId() == id && (server.getType().name().equalsIgnoreCase(typePart)
                            || server.getType().getName().replace(" ", "").equalsIgnoreCase(typePart))) {
                        bind(server);
                        return server;
                    }
                }
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    public List<Server> getServerList(Predicate<Server> predicate) {
        return list().stream()
                .filter(Objects::nonNull)
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public List<Server> list() {
        RedisDatabase r = redis();
        if (r == null) return Collections.emptyList();
        try {
            List<Server> servers = r.loadAll(SERVER_KEY, Server.class);
            if (servers == null) return Collections.emptyList();
            List<Server> out = new ArrayList<>();
            for (Server s : servers) {
                if (s == null || s.getType() == null) continue;
                bind(s);
                out.add(s);
            }
            return out;
        } catch (Exception e) {
            Lands.getLogger().warning("[ServerData] Falha ao listar servidores: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public int getOnlinePlayers(ServerType type) {
        if (type == null) return 0;
        int total = 0;
        for (Server server : getServerList(s -> s.getType() == type && !s.isDead())) {
            total += Math.max(0, server.getOnlinePlayers());
        }
        return total;
    }

    public void delete(Server server) {
        if (server == null || server.getType() == null) return;
        RedisDatabase r = redis();
        if (r == null) return;
        try {
            r.delete(SERVER_KEY + key(server.getType(), server.getPort()));
        } catch (Exception e) {
            Lands.getLogger().warning("[ServerData] Falha ao remover servidor " + server + ": " + e.getMessage());
        }
    }

    public void updatePlayerCounter(int onlinePlayers) {
        Server me = local();
        if (me == null) return;
        me.setOnlinePlayers(Math.max(0, onlinePlayers));
        me.heartbeat();
        save(me);
    }

    public void stop() {
        try {
            if (local != null) {
                delete(local);
            }
        } catch (Exception e) {
            Lands.getLogger().warning("[ServerData] Falha ao parar servidor local: " + e.getMessage());
        }
    }

    public List<Server> getAll() {
        return list();
    }

    public int getOnlinePlayers() {
        return getTotalOnline();
    }

    public int getTotalOnline() {
        return list().stream().filter(s -> !s.isDead()).mapToInt(Server::getOnlinePlayers).sum();
    }

    public int getTotalOnline(ServerType... types) {
        if (types == null) return 0;
        int sum = 0;
        for (ServerType type : types) sum += getOnlinePlayers(type);
        return sum;
    }

    protected String key(ServerType type, int port) {
        return type.name().toLowerCase() + ":" + port;
    }
}
