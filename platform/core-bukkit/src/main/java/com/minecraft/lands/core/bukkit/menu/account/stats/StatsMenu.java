package com.minecraft.lands.core.bukkit.menu.account.stats;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import com.minecraft.lands.core.bukkit.menu.server.arcade.mode.bedwars.stats.BedWarsStatsMenu;
import com.minecraft.lands.core.server.type.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class StatsMenu extends Menu {

    private final Account target;

    public StatsMenu(Player player, Account target, Menu last) {
        super(player, "Estatísticas", last, 5);
        this.target = target;
    }

    @Override
    public void handle() {
        clear();
        int slot = 10;
        for (ServerType server : ServerType.values()) {
            if (!server.isArcade()) continue;
            Material icon = iconFor(server);
            addItem(slot, Item.of(icon, "§a" + server.getName(), "§7Modo competitivo da rede.", "", "§eClique para ver!").click(event -> {
                sound(MenuSound.PAGINATED);
                if (server == ServerType.BEDWARS) new BedWarsStatsMenu(getPlayer(), this).handle();
                else new StatsInfoMenu(getPlayer(), target, server, this).handle();
            }));
            slot++;
            if (slot == 17) slot = 19;
        }
        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }

    private Material iconFor(ServerType server) {
        switch (server) {
            case BEDWARS: return Material.BED;
            case DUELS: return Material.IRON_SWORD;
            case AQUATIC: return Material.WATER_BUCKET;
            case PVP: return Material.DIAMOND_SWORD;
            default: return Material.PAPER;
        }
    }
}
