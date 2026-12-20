package com.minecraft.lands.core.bukkit.menu.server.arcade.editor;

import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.arcade.ArcadeHolder;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ArcadeEditingMenu extends Menu {

    private final ArcadeCategory category;

    public ArcadeEditingMenu(Player player, ArcadeCategory category, Menu last) {
        super(player, "Editor - " + category.getName(), last, 4);
        this.category = category;
    }

    @Override
    public void handle() {
        clear();
        ArcadeHolder holder = BukkitCore.getManager().getArcade() == null ? null : BukkitCore.getManager().getArcade().read(category);
        int rooms = holder == null ? 0 : holder.getRooms().size();
        int maps = holder == null ? 0 : holder.getMaps().size();
        int players = holder == null ? 0 : holder.getRooms().stream().mapToInt(r -> r.getPlayers().size()).sum();

        addItem(10, Item.of(Material.NAME_TAG, "§aModo", "§7Nome: §f" + category.getName(), "§7Servidor: §f" + category.getServer().getName(), "§7ID: §f" + category.name()));
        addItem(12, Item.of(Material.COMPASS, "§aEstado", "§7Jogando agora: §f" + players, "§7Salas: §f" + rooms, "§7Mapas: §f" + maps));
        addItem(14, Item.of(Material.BOOK, "§aSlots/Tipos", "§7Slots: §f" + category.getSlots().size(), "§7Tipos: §f" + category.getTypes().size(), "§7Features: §f" + category.getFeatures().size()));
        addItem(16, Item.of(Material.PAPER, "§aCategorias servidor", "§7Total no servidor: §f" + ArcadeCategory.of(category.getServer()).size(), "§7É arcade: §f" + (category.getServer().isArcade() ? "Sim" : "Não")));

        addItem(22, Item.of(Material.REDSTONE_TORCH_ON, "§eRecarregar visão", "§7Atualiza as informações exibidas.", "", "§eClique para atualizar!").click(e -> {
            sound(MenuSound.SUCCESS);
            handle();
        }));

        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }
}
