package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class PingCommand implements CommandInheritor {

    @Command(name = "ping", aliases = {"latency"})
    public void ping(BukkitCommandContext context) {
        Account account = context.getAccount();
        Player player = context.getPlayer();
        int ping = ((CraftPlayer) player).getHandle().ping;
        String color = ping < 80 ? "§a" : ping < 160 ? "§e" : "§c";
        account.send("§aSeu ping: " + color + ping + "ms§a.");
    }
}
