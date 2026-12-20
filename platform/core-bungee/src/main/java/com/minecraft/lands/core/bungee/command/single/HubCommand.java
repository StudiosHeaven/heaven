package com.minecraft.lands.core.bungee.command.single;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bungee.command.structure.BungeeCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.server.type.ServerType;

public class HubCommand implements CommandInheritor {

    @Command(name = "lobby", aliases = {"hub", "l"})
    public void lobby(BungeeCommandContext context) {
        Account account = context.getAccount();
        if (account.getServerType() != null && account.getServerType().isLobby()) {
            account.send("§cVocê já está em um lobby.");
            return;
        }
        account.send("§aConectando você a um lobby...");
        account.redirectToHub();
    }
}
