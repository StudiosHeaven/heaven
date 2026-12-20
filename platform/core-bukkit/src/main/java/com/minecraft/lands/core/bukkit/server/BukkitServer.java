package com.minecraft.lands.core.bukkit.server;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.data.list.server.ServerData;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.server.Server;
import org.bukkit.Bukkit;

public class BukkitServer extends ServerData {

    private boolean scheduled;

    public BukkitServer() {
        super();
    }

    @Override
    public Server start(int maxPlayers) {
        Server server = super.start(maxPlayers);
        syncRuntime();
        schedule();
        return server;
    }

    private synchronized void schedule() {
        if (scheduled) return;
        BukkitCore plugin = BukkitCore.getInstance();
        if (plugin == null) return;
        scheduled = true;
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::run, 20L, 60L);
    }

    public void run() {
        try {
            syncRuntime();
            Server me = local();
            me.heartbeat();
            save(me);
        } catch (Exception e) {
            Lands.getLogger().warning("[BukkitServer] Falha no heartbeat do servidor: " + e.getMessage());
        }
    }

    private void syncRuntime() {
        try {
            Server me = local();
            me.setOnlinePlayers(Bukkit.getOnlinePlayers().size());
            me.setMaxPlayers(Bukkit.getMaxPlayers());
        } catch (Throwable ignored) {
        }
    }
}
