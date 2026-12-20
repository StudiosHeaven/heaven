package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;

public class StoreCommand implements CommandInheritor {

    @Command(name = "loja", aliases = {"store", "shop"})
    public void store(BukkitCommandContext context) {
        context.getAccount().send(" ");
        context.getAccount().send("§6§lLOJA §7" + Constant.ARROW_SYMBOL + " §fAdquira ranks e itens em: §e" + Constant.SERVER_STORE);
        context.getAccount().send(" ");
    }
}
