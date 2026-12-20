package com.minecraft.lands.core.bukkit.menu.server.arcade.mode.bedwars;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.arcade.room.slot.Slot;
import com.minecraft.lands.core.arcade.route.ArcadeRouteContext;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import com.minecraft.lands.core.bukkit.menu.server.arcade.mode.bedwars.stats.BedWarsStatsMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class BedWarsMenu extends Menu {

    public BedWarsMenu(Player player) {
        super(player, "BedWars", 4);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());

        addItem(10, Item.of(Material.BED, "§aJogar Solo", "§7Entre rapidamente em uma partida solo.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.BEDWARS_SOLO, Slot.SOLO)));
        addItem(11, Item.of(Material.BED, "§aJogar Duplas", "§7Entre rapidamente em uma partida duplas.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.BEDWARS_DUO, Slot.DUO)));
        addItem(12, Item.of(Material.BED, "§aJogar Trios", "§7Entre rapidamente em uma partida trios.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.BEDWARS_TRIO, Slot.TRIO)));
        addItem(13, Item.of(Material.BED, "§aJogar Quartetos", "§7Entre rapidamente em uma partida quartetos.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.BEDWARS_QUARTET, Slot.QUARTET)));

        addItem(15, Item.of(Material.IRON_SWORD, "§a1v1/2v2/3v3/4v4", "§7Modos versus disponíveis.", "§7Clique para jogar 1v1.", "", "§eClique para jogar!").click(e -> quickPlay(ArcadeCategory.BEDWARS_VERSUS_SOLO, Slot.SOLO)));

        addItem(16, Item.of(Material.PAPER, "§aSuas estatísticas", "§7Veja seu desempenho no BedWars.", "", "§eClique para ver!").click(e -> {
            sound(MenuSound.PAGINATED);
            new BedWarsStatsMenu(getPlayer(), this).handle();
        }));

        addItem(22, Item.of(Material.COMPASS, "§eDica", "§7Use §f/jogar bedwars §7ou os NPCs", "§7do lobby para escolher modos/mapas."));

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
