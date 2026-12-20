package com.minecraft.lands.core.bukkit.menu.server.arcade.mode.aquatic;

import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.arcade.room.slot.Slot;
import com.minecraft.lands.core.arcade.route.ArcadeRouteContext;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class AquaticMenu extends Menu {

    public AquaticMenu(Player player) {
        super(player, "Aquatic", 4);
    }

    @Override
    public void handle() {
        clear();

        addItem(11, Item.of(Material.WATER_BUCKET, "§aAquatic Solo", "§7Modo aquatic solo.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.AQUATIC_SOLO, Slot.SOLO)));
        addItem(13, Item.of(Material.WATER_BUCKET, "§aAquatic Duplas", "§7Modo aquatic duplas.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.AQUATIC_DUO, Slot.DUO)));
        addItem(15, Item.of(Material.WATER_BUCKET, "§aAquatic Enchente", "§7Sobreviva à enchente.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.AQUATIC_FLOOD, Slot.SOLO)));

        addItem(22, Item.of(Material.COMPASS, "§eDica", "§7Escolha um modo para entrar na fila."));

        addCloseButton();
        display();
    }

    private void quickPlay(ArcadeCategory category, Slot slot) {
        sound(MenuSound.DONE);
        close();
        ArcadeRouteContext route = ArcadeRouteContext.builder()
                .arcade(category)
                .slot(slot)
                .join(Join.PLAYER)
                .build();
        new ArenaSearchMessage(getPlayer().getUniqueId(), route).send();
        getPlayer().sendMessage("§aProcurando sala de §f" + category.getName() + "§a...");
    }
}
