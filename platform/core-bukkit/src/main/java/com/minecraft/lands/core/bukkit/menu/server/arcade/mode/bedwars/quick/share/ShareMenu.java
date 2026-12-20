package com.minecraft.lands.core.bukkit.menu.server.arcade.mode.bedwars.quick.share;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import com.minecraft.lands.core.member.list.bedwars.objects.menu.item.BedItem;
import com.minecraft.lands.core.member.list.bedwars.objects.metadata.objects.share.FavoriteItemShare;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ShareMenu extends Menu {

    private final FavoriteItemShare share;

    public ShareMenu(Player player, FavoriteItemShare share) {
        super(player, "Favoritos de " + share.getSenderName(), 5);
        this.share = share;
    }

    @Override
    public void handle() {
        clear();
        addItem(4, Item.of(Material.NETHER_STAR, "§a§lItens favoritos",
                "",
                "§fDe: §7" + share.getSenderName(),
                "§fItens: §7" + share.getItems().size(),
                "",
                "§eClique em um item para ver detalhes."));

        int slot = 19;
        for (BedItem item : share.getItems()) {
            if (slot > 34) break;
            String name = item == null ? "Item" : (item.getName() == null ? "Item" : item.getName());
            int itemSlot = item == null ? -1 : item.getSlot();
            addItem(slot++, Item.of(Material.PAPER, "§e" + name,
                    "§7Slot: §f" + itemSlot,
                    "",
                    "§aClique para copiar o nome.").click(e -> {
                Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
                if (account != null) account.send("§aItem favorito: §f" + name + " §7(slot " + itemSlot + ")");
                sound(MenuSound.PAGINATED);
            }));
        }

        if (share.getItems() == null || share.getItems().isEmpty()) {
            addItem(22, Item.of(Material.BARRIER, "§cNenhum item compartilhado", "§7Esse jogador não enviou itens."));
        }

        addCloseButton();
        display();
    }
}
