package com.minecraft.lands.core.bukkit.menu.server.arcade.viewer;

import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.api.viewer.MenuViewer;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ViewerMenu extends Menu {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final MenuViewer viewer;

    public ViewerMenu(Player player, MenuViewer viewer) {
        super(player, "Inventário: " + viewer.getNickName(), null, 6);
        this.viewer = viewer;
    }

    @Override
    public void handle() {
        clear();
        addItem(4, Item.of(Material.CHEST, "§aVisualizador de Inventário",
                "§fJogador: §7" + viewer.getNickName(),
                "§fModo: §7" + viewer.getMode(),
                "§fVida final: §7" + viewer.getFinalLife(),
                "§fGerado em: §7" + SDF.format(new Date(viewer.getEndedAt())),
                "§fID: §7" + viewer.getId(),
                "",
                "§7O snapshot está salvo em base64 no viewer."));

        addItem(22, Item.of(Material.PAPER, "§eDados do snapshot",
                "§7Use este ID para referência interna:",
                "§f" + viewer.getId(),
                "",
                "§7(Visualização completa de itens pode ser",
                "§7expandida conforme o formato do snapshot.)"));

        addCloseButton();
        display();
    }
}
