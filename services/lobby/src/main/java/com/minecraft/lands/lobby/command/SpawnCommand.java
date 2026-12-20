package com.minecraft.lands.lobby.command;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.lobby.Lobby;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class SpawnCommand implements CommandInheritor {

    @Command(name = "spawn", aliases = {"lobbyspawn"})
    public void spawn(BukkitCommandContext context) {
        Account account = context.getAccount();
        Player player = context.getPlayer();
        Location spawn = Lobby.getLoader().getArchitect().getLocation("spawn");
        if (spawn == null) {
            player.teleport(player.getWorld().getSpawnLocation());
            account.send("§eTeleportado para o spawn padrão (ponto 'spawn' não configurado).");
            return;
        }
        player.teleport(spawn);
        account.send("§aVocê foi teleportado para o spawn.");
    }
}
