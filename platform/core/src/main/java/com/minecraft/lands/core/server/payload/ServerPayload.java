package com.minecraft.lands.core.server.payload;

import com.minecraft.lands.core.server.payload.whitelist.ServerWhitelist;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServerPayload {

    private long startedAt = System.currentTimeMillis();
    private boolean maintenance;
    private String motd = "";
    private ServerWhitelist whitelist = new ServerWhitelist();

    public ServerWhitelist getWhitelist() {
        if (whitelist == null) whitelist = new ServerWhitelist();
        return whitelist;
    }

    public boolean isMaintenance() {
        return maintenance;
    }

    public String getMotd() {
        return motd == null ? "" : motd;
    }
}
