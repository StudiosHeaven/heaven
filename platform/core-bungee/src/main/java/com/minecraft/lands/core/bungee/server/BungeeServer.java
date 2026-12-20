package com.minecraft.lands.core.bungee.server;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.data.list.server.ServerData;
import com.minecraft.lands.core.bungee.BungeeCore;
import com.minecraft.lands.core.server.Server;
import com.minecraft.lands.core.server.type.ServerType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class BungeeServer extends ServerData {

    private boolean scheduled;

    public BungeeServer() {
        super();
        schedule();
    }

    private synchronized void schedule() {
        if (scheduled) return;
        BungeeCore plugin = BungeeCore.getInstance();
        if (plugin == null) return;
        scheduled = true;
        ProxyServer.getInstance().getScheduler().schedule(plugin, this::tick, 1L, 3L, TimeUnit.SECONDS);
    }

    @Override
    public synchronized Server local() {
        if (local != null) return local;
        local = new Server(ServerType.BUNGEE, 1, resolveProxyPort());
        local.setMaxPlayers(0);
        bind(local);
        return local;
    }

    private void tick() {
        try {
            Server me = local();
            me.setOnlinePlayers(ProxyServer.getInstance().getOnlineCount());
            me.heartbeat();
            save(me);
        } catch (Exception e) {
            Lands.getLogger().warning("[BungeeServer] Falha no heartbeat do proxy: " + e.getMessage());
        }
    }

    private int resolveProxyPort() {
        try {
            if (!ProxyServer.getInstance().getConfig().getListeners().isEmpty()) {
                return ProxyServer.getInstance().getConfig().getListeners().iterator().next().getHost().getPort();
            }
        } catch (Throwable ignored) { }
        return 25565;
    }

    @Override
    public List<Server> list() {
        List<Server> out = super.list();
        for (Server s : out) attachProxyInfo(s);
        return out;
    }

    @Override
    public List<Server> getServerList(Predicate<Server> filter) {
        List<Server> out = super.getServerList(filter);
        for (Server s : out) attachProxyInfo(s);
        return out;
    }

    @Override
    protected void resolveProxy(Server server) {
        attachProxyInfo(server);
    }

    private void attachProxyInfo(Server server) {
        if (server == null || server.getType() == null) return;
        try {
            Map<String, ServerInfo> servers = ProxyServer.getInstance().getServers();
            if (servers == null || servers.isEmpty()) return;

            String proxyName = server.getProxyName();
            ServerInfo direct = servers.get(proxyName);
            if (direct == null) direct = servers.get(proxyName.toLowerCase());
            if (direct == null) direct = servers.get(proxyName.toUpperCase());
            if (direct != null) {
                server.setProxyServer(direct);
                return;
            }

            for (Map.Entry<String, ServerInfo> e : servers.entrySet()) {
                ServerInfo info = e.getValue();
                if (info == null) continue;
                String name = e.getKey();
                if (name != null) {
                    String n = name.trim().toLowerCase();
                    String expected = (server.getType().name().toLowerCase() + "-" + server.getId());
                    if (n.equals(expected) || n.equals(server.getType().name().toLowerCase() + server.getId())) {
                        server.setProxyServer(info);
                        return;
                    }
                }
                InetSocketAddress addr = info.getAddress();
                if (addr != null && addr.getPort() == server.getPort()) {
                    server.setProxyServer(info);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
