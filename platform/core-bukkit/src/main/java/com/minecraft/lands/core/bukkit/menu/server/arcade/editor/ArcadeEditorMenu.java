package com.minecraft.lands.core.bukkit.menu.server.arcade.editor;

import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import com.minecraft.lands.core.server.type.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ArcadeEditorMenu extends Menu {

    private final ServerType server;

    public ArcadeEditorMenu(Player player, ServerType server, Menu last) {
        super(player, "Editor - " + server.getName(), last, 5);
        this.server = server;
    }

    @Override
    public void handle() {
        clear();
        List<ArcadeCategory> categories = ArcadeCategory.of(server);
        int slot = 10;
        for (ArcadeCategory category : categories) {
            if (slot % 9 == 8) slot += 2;
            if (slot > 34) break;
            Material mat;
            try { mat = Material.getMaterial(category.getIconId()); } catch (Exception e) { mat = null; }
            if (mat == null) mat = Material.PAPER;
            addItem(slot, Item.of(mat, "§a" + category.getName(), "§7Servidor: §f" + server.getName(), "§7Jogadores: §f" + category.getPlayingNow(), "", "§eClique para gerenciar!").click(e -> {
                sound(MenuSound.PAGINATED);
                new ArcadeEditingMenu(getPlayer(), category, this).handle();
            }));
            slot++;
        }
        if (categories.isEmpty()) addItem(22, Item.of(Material.BARRIER, "§cNenhum modo encontrado", "§7Este servidor não possui modos cadastrados."));
        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }
}
