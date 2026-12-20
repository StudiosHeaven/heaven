package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.server.Server;
import com.minecraft.lands.core.server.type.ServerType;

public class OnlineCommand implements CommandInheritor {

    @Command(name = "online", aliases = {"gonline", "players"})
    public void online(BukkitCommandContext context) {
        Account account = context.getAccount();
        Server local = Lands.getServerData().local();
        int localOnline = local == null ? 0 : local.getOnlinePlayers();
        int network = Lands.getServerData().getTotalOnline();
        account.send("§aJogadores neste servidor: §f" + localOnline + "§a. Total na rede: §f" + network + "§a.");
        ServerType type = Lands.getServerType();
        if (type != null) {
            account.send("§7Servidor: §f" + (local == null ? type.getName() : local.getNameAndId()) + " §8| §7Tipo: §f" + type.getName());
        }
    }
}
