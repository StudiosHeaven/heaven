package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;

public class DiscordCommand implements CommandInheritor {

    @Command(name = "discord", aliases = {"dc"})
    public void discord(BukkitCommandContext context) {
        context.getAccount().send(" ");
        context.getAccount().send("§9§lDISCORD §7" + Constant.ARROW_SYMBOL + " §fEntre na nossa comunidade: §b" + Constant.SERVER_DISCORD);
        context.getAccount().send(" ");
    }
}
