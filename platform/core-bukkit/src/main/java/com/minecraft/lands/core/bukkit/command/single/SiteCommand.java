package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;

public class SiteCommand implements CommandInheritor {

    @Command(name = "site", aliases = {"website"})
    public void site(BukkitCommandContext context) {
        context.getAccount().send(" ");
        context.getAccount().send("§a§lSITE §7" + Constant.ARROW_SYMBOL + " §fAcesse: §e" + Constant.SERVER_WEBSITE);
        context.getAccount().send(" ");
    }
}
