package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.arcade.ArcadeHolder;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.arcade.route.ArcadeRouteContext;
import com.minecraft.lands.core.arcade.room.slot.Slot;
import com.minecraft.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;

public class PlayAgainCommand implements CommandInheritor {

    @Command(name = "playagain", aliases = {"jogarnovamente", "again"})
    public void playAgain(BukkitCommandContext context) {
        Account account = context.getAccount();
        ArcadeRouteContext current = account.getArcadeRoute();

        ArcadeCategory category = current != null ? current.getArcade() : null;
        Slot slot = current != null ? current.getSlot() : null;

        if (category == null) {
            for (ArcadeHolder holder : BukkitCore.getManager().getArcade().getArcades()) {
                if (holder.getCategory() != null) {
                    category = holder.getCategory();
                    if (slot == null && !category.getSlots().isEmpty()) slot = category.getSlots().get(0);
                    break;
                }
            }
        }

        if (category == null) {
            account.send("§cNão foi possível encontrar uma sala para jogar novamente.");
            return;
        }
        if (slot == null) slot = category.getSlots().isEmpty() ? null : category.getSlots().get(0);
        if (slot == null) {
            account.send("§cEste modo não possui slots disponíveis no momento.");
            return;
        }

        ArcadeRouteContext route = ArcadeRouteContext.builder().arcade(category).slot(slot).build();
        account.send("§aProcurando uma nova sala de §e" + category.getName() + "§a...");
        new ArenaSearchMessage(account.getId(), route).send();
    }
}
