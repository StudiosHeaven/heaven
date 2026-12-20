package com.minecraft.lands.core.bukkit.menu.server.arcade.map;

import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.arcade.ArcadeHolder;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.arcade.room.map.Map;
import com.minecraft.lands.core.arcade.room.slot.Slot;
import com.minecraft.lands.core.arcade.room.type.Type;
import com.minecraft.lands.core.arcade.route.ArcadeRouteContext;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class ArcadeMapMenu extends Menu {

    private final ArcadeCategory arcade;
    private final Type type;

    public ArcadeMapMenu(Player player, ArcadeCategory arcade, Type type, Menu last) {
        super(player, "Mapas - " + arcade.getName(), last, 5);
        this.arcade = arcade;
        this.type = type;
    }

    @Override
    public void handle() {
        clear();

        ArcadeHolder holder = BukkitCore.getManager() == null ? null : (BukkitCore.getManager().getArcade() == null ? null : BukkitCore.getManager().getArcade().read(arcade));
        List<Map> maps = holder == null ? Collections.<Map>emptyList() : holder.getMaps();

        addItem(4, Item.of(Material.MAP, "§aSelecionar mapa", "§7Modo: §f" + arcade.getName(), "§7Tipo: §f" + type.getName(), "§7Mapas disponíveis: §f" + maps.size(), "", "§7Clique em um mapa para entrar na fila.", "§7A seleção envia para o matchmaking da categoria."));

        if (maps.isEmpty()) {
            addItem(22, Item.of(Material.PAPER, "§eNenhum mapa local carregado", "§7Este servidor não possui mapas locais.", "§7Use jogar rápido para entrar automaticamente.", "", "§eClique para jogar rápido!").click(e -> quickPlay()));
        } else {
            int slot = 19;
            for (Map map : maps) {
                if (slot >= 35) break;
                final Map selected = map;
                addItem(slot++, Item.of(Material.EMPTY_MAP, "§a" + selected.getName(), "§7Categoria: §f" + arcade.getName(), "§7Tipo: §f" + type.getName(), "§7ID: §f" + selected.getId(), "", "§eClique para jogar!").click(e -> {
                    sound(MenuSound.DONE);
                    quickPlay(selected.getName(), selected.getId());
                }));
            }
        }

        addItem(40, Item.of(Material.COMPASS, "§aJogar rápido", "§7Entra na melhor sala disponível.", "", "§eClique para jogar!").click(e -> quickPlay()));

        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }

    private void quickPlay() {
        quickPlay(null, 0);
    }

    private void quickPlay(String mapName) {
        quickPlay(mapName, 0);
    }

    private void quickPlay(String mapName, int mapId) {
        sound(MenuSound.DONE);
        close();
        Slot s = arcade.getSlots().isEmpty() ? Slot.SOLO : arcade.getSlots().get(0);
        ArcadeRouteContext route = ArcadeRouteContext.builder()
                .arcade(arcade)
                .slot(s)
                .join(Join.PLAYER)
                .type(type)
                .mapId(mapId)
                .build();
        new ArenaSearchMessage(getPlayer().getUniqueId(), route).send();
        getPlayer().sendMessage(mapName == null
                ? "§aProcurando sala de §f" + arcade.getName() + "§a..."
                : "§aProcurando sala de §f" + arcade.getName() + " §7(mapa preferido: §f" + mapName + "§7)§a...");
    }
}
