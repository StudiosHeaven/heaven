package com.minecraft.lands.core.backend.data.list.server;

import com.minecraft.lands.core.account.context.objects.route.RouteContext;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class RouteData {

    private final RedisDatabase redis;
    private final String ROUTE_KEY = "route:";

    public void save(RouteContext route) {
        if (route == null || route.getSenderId() == null) return;
        redis.save(ROUTE_KEY + route.getSenderId(), route);
    }

    public RouteContext of(UUID senderId) {
        if (senderId == null) return null;
        return redis.load(ROUTE_KEY + senderId, RouteContext.class);
    }

    public void delete(UUID senderId) {
        if (senderId == null) return;
        redis.delete(ROUTE_KEY + senderId);
    }
}
