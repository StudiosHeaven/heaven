package com.minecraft.lands.core.bukkit.event.type.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.minecraft.lands.core.bukkit.event.EventHandler;
import lombok.Getter;

@Getter
public class ServerRedisMessageEvent extends EventHandler {

    private final String channel;
    private final String message;
    private final JsonObject json;

    public ServerRedisMessageEvent(String channel, String message) {
        this.channel = channel;
        this.message = message;
        JsonObject parsed = null;
        try {
            if (message != null && !message.isEmpty()) {
                parsed = new JsonParser().parse(message).getAsJsonObject();
            }
        } catch (Exception ignored) {
            parsed = null;
        }
        this.json = parsed;
    }
}
