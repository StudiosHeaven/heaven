package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import org.bukkit.Bukkit;

public class GgCommand implements CommandInheritor {

    @Command(name = "gg", aliases = {"goodgame", "bomjogo"})
    public void gg(BukkitCommandContext context) {
        String name = context.getAccount().getColoredName();
        Bukkit.broadcastMessage("§a§lGG! §f" + name + " §7desejou boa partida!");
    }
}

