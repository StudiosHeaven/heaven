package com.minecraft.lands.core.bukkit.menu.server.arcade.info;

import com.minecraft.lands.core.arcade.ArcadeHolder;
import com.minecraft.lands.core.arcade.room.Room;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ArcadeInfoMenu extends Menu {

    private final ArcadeHolder holder;

    public ArcadeInfoMenu(Player player, ArcadeHolder holder, Menu last) {
        super(player, "Info - " + holder.getCategory().getName(), last, 6);
        this.holder = holder;
    }

    public ArcadeInfoMenu(Player player, ArcadeHolder holder) {
        this(player, holder, null);
    }

    @Override
    public void handle() {
        clear();
        int players = holder.getRooms().stream().mapToInt(r -> r.getPlayers().size()).sum();
        addItem(4, Item.of(Material.BOOK, "§a§l" + holder.getCategory().getName(),
                "",
                "§fCategoria: §7" + holder.getCategory().name(),
                "§fSalas carregadas: §7" + holder.getRooms().size(),
                "§fJogadores: §7" + players,
                "§fMapas: §7" + holder.getMaps().size(),
                "",
                "§eClique em uma sala para detalhes."));

        int slot = 19;
        for (Room room : holder.getRooms()) {
            if (slot >= 44) break;
            String mapName = room.getMap() == null ? "?" : room.getMap().getName();
            addItem(slot++, Item.of(Material.MAP, "§eSala #" + room.getId() + " §7(" + mapName + ")",
                    "§fMapa: §7" + mapName,
                    "§fJogadores: §7" + room.getPlayers().size() + "/" + room.getMaxPlayers(),
                    "§fFase: §7" + (room.getPhase() == null ? "?" : room.getPhase().name()),
                    "§fTipo: §7" + (room.getType() == null ? "?" : room.getType().name()),
                    "§fSlot: §7" + (room.getSlot() == null ? "?" : room.getSlot().name()),
                    "", "§7Sala ativa do arcade.").click(e -> sound(MenuSound.PAGINATED)));
        }

        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }
}
