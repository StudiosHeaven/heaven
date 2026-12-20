package com.minecraft.lands.core.bukkit.menu.server.arcade.mode.duels;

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

public class DuelsMenu extends Menu {

    public DuelsMenu(Player player) {
        super(player, "Duels", 4);
    }

    @Override
    public void handle() {
        clear();

        addItem(10, Item.of(Material.IRON_SWORD, "§aSimulator", "§7Duelo Simulator.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_SIMULATOR, Slot.SOLO)));
        addItem(11, Item.of(Material.MUSHROOM_SOUP, "§aSoup", "§7Duelo Soup.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_SOUP, Slot.SOLO)));
        addItem(12, Item.of(Material.IRON_FENCE, "§aGladiator", "§7Duelo Gladiator.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_GLADIATOR, Slot.SOLO)));
        addItem(13, Item.of(Material.STICK, "§aSumo", "§7Empurre o oponente para fora.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_SUMO, Slot.SOLO)));
        addItem(14, Item.of(Material.BOW, "§aUHC", "§7Duelo UHC.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_UHC, Slot.SOLO)));
        addItem(15, Item.of(Material.DIAMOND_CHESTPLATE, "§aBoxing", "§7Duelo Boxing.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_BOXING, Slot.SOLO)));
        addItem(16, Item.of(Material.FIREBALL, "§aFireball", "§7Duelo Fireball.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.DUELS_FIREBALL, Slot.SOLO)));

        addItem(22, Item.of(Material.COMPASS, "§eDica", "§7Escolha um modo para entrar na fila.", "§7Você também pode usar §f/jogar§7."));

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
