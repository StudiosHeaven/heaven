package com.minecraft.lands.core.bukkit.event.type.server;

import com.minecraft.lands.core.bukkit.event.EventHandler;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.List;

@Getter
public class ServerChatEvent extends EventHandler {

    private final Player sender;
    private final String message;
    private final List<Player> recipients;

    public ServerChatEvent(Player sender, String message, List<Player> recipients) {
        this.sender = sender;
        this.message = message;
        this.recipients = recipients;
    }
}
