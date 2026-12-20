package com.minecraft.lands.core.bukkit.menu.server.arcade.custom;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.arcade.ArcadeHolder;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import com.minecraft.lands.core.bukkit.menu.server.arcade.info.ArcadeInfoMenu;
import com.minecraft.lands.core.server.type.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class CustomArcadeMenu extends Menu {

    public CustomArcadeMenu(Player player) {
        super(player, "Jogos", 5);
    }

    public CustomArcadeMenu(Player player, Menu last) {
        super(player, "Jogos", last, 5);
    }

    @Override
    public void handle() {
        clear();
        ServerType current = Lands.getServerType();
        ArcadeHolder holder = BukkitCore.getManager().getArcade().read(current);
        int players = holder == null ? 0 : holder.getRooms().stream().mapToInt(r -> r.getPlayers().size()).sum();

        addItem(13, Item.of(Material.COMPASS, "§a§l" + current.getName(),
                "",
                "§fStatus: " + (holder == null ? "§cIndisponível" : "§aDisponível"),
                "§fSalas: §7" + (holder == null ? 0 : holder.getRooms().size()),
                "§fJogadores: §7" + players,
                "",
                holder == null ? "§cNenhum holder carregado." : "§eClique para ver detalhes.")
                .click(e -> {
                    if (holder == null) { sound(MenuSound.ERROR); return; }
                    sound(MenuSound.PAGINATED);
                    new ArcadeInfoMenu(getPlayer(), holder, this).handle();
                }));

        addItem(31, Item.of(Material.PAPER, "§eFila rápida",
                "§7Use §f/jogar " + current.name().toLowerCase() + " §7para entrar.",
                "",
                "§7Atalho de matchmaking.")
                .click(e -> { sound(MenuSound.PAGINATED); close(); getPlayer().performCommand("jogar " + current.name().toLowerCase()); }));

        addCloseButton();
        display();
    }
}
