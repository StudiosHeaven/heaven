package com.minecraft.lands.core.bukkit.api.npc.type.server;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.bukkit.api.npc.Npc;
import com.mojang.authlib.properties.Property;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class NpcServer extends Npc {

    public NpcServer(Location location) {
        super(location);
    }

    public NpcServer(Location location, Property textures) {
        super(location);
        if (textures != null) updateTexture(textures);
    }

    @Override
    public void display() {
        super.display();
        Lands.getPlatform().runSync(() -> {
            for (Player player : getWorld().getPlayers()) {
                spawnTo(player);
            }
        }, 2L);
    }

    @Override
    public void destroy() {
        super.destroy();
        for (Player player : getViewers()) {
            despawnTo(player);
        }
    }
}
