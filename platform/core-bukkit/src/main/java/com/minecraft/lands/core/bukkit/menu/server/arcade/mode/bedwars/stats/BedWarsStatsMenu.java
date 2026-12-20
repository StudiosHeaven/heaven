package com.minecraft.lands.core.bukkit.menu.server.arcade.mode.bedwars.stats;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.member.list.bedwars.BedMember;
import com.minecraft.lands.core.server.type.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class BedWarsStatsMenu extends Menu {

    public BedWarsStatsMenu(Player player, Menu last) {
        super(player, "BedWars - Estatísticas", last, 5);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
        if (account == null) {
            getPlayer().closeInventory();
            return;
        }
        BedMember member = (BedMember) account.loadMember(ServerType.BEDWARS);
        if (member == null) {
            addItem(22, Item.of(Material.BARRIER, "§cSem dados", "§7Não foi possível carregar suas estatísticas."));
            addBackButton();
            display();
            return;
        }

        addItem(10, Item.of(Material.IRON_SWORD, "§aCombate", "§7Abates: §f" + member.getTotalKills(), "§7Abates finais: §f" + member.getTotalFinalKills(), "§7Assistências: §f" + member.getTotalAssists()));
        addItem(12, Item.of(Material.BED, "§aObjetivos", "§7Camas destruídas: §f" + member.getTotalBedDestruction(), "§7Vitórias: §f" + member.getTotalWins(), "§7Derrotas: §f" + member.getTotalDefeats()));
        addItem(14, Item.of(Material.PAPER, "§aPartidas", "§7Partidas: §f" + member.getTotalMatches(), "§7Winstreak: §f" + member.getTotalWinstreak(), "§7Maior winstreak: §f" + member.getTotalHighWinstreak()));
        addItem(16, Item.of(Material.EMERALD, "§aProgresso", "§7Nível: §f" + member.getLevel(), "§7XP: §f" + member.getLevelXp(), "§7Moedas: §f" + member.getCoins()));
        addItem(22, Item.of(Material.NAME_TAG, "§ePerfil BedWars", "§7Perfil: §f" + member.getMetadata().getProfile(), "§7Compartilhamento: §f" + member.getMetadata().getShare()));

        if (isReturnable()) addBackButton(); else addCloseButton();
        display();
    }
}
