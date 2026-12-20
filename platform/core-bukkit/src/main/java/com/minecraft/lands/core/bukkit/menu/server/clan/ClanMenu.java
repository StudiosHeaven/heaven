package com.minecraft.lands.core.bukkit.menu.server.clan;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.clan.Clan;
import com.minecraft.lands.core.api.clan.member.ClanMember;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

public class ClanMenu extends Menu {

    public ClanMenu(Player player, Menu last) {
        super(player, "Clan", last, 4);
    }

    public ClanMenu(Player player, Clan clan, Menu last) {
        super(player, "Clan - " + (clan == null ? "?" : clan.getName()), last, 4);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
        if (account == null) {
            getPlayer().closeInventory();
            return;
        }

        Clan clan = account.getClan();
        if (clan == null) {
            addItem(13, Item.of(Material.PAPER, "§c§lSem clan",
                    "§7Você não está em um clan.",
                    "§7Use §f/clan criar <nome> <tag>§7 para criar."));
            addCloseButton();
            display();
            return;
        }

        addItem(4, Item.of(Material.BANNER, "§a§l" + clan.getName() + " §7[" + clan.getTag() + "]",
                "§fLíder: §7" + safeName(clan.getLeader()),
                "§fMembros: §7" + clan.getMembers().size(),
                "",
                "§eGerencie seu clan com /clan."));

        int slot = 19;
        for (Map.Entry<UUID, ClanMember> entry : clan.getMembers().entrySet()) {
            if (slot > 25) break;
            UUID uuid = entry.getKey();
            ClanMember cm = entry.getValue();
            Account target = Lands.getAccountController().of(uuid);
            String name = target != null ? target.getNickname() : (cm != null && cm.getName() != null ? cm.getName() : uuid.toString().substring(0, 8));
            boolean leader = clan.isLeader(uuid);
            boolean online = target != null && target.isOnline();
            addItem(slot++, Item.of(Material.SKULL_ITEM, (online ? "§a" : "§c") + name,
                    "§fCargo: §7" + (leader ? "Líder" : (cm != null && cm.getRole() != null ? cm.getRole().getName() : "Membro")),
                    "§fStatus: " + (online ? "§aOnline" : "§cOffline")));
        }

        boolean isLeader = clan.isLeader(account.getId());
        if (isLeader) {
            addItem(30, Item.of(Material.TNT, "§c§lDeletar clan", "§7Clique para deletar o clan (ação permanente).")
                    .click(event -> {
                        clan.disband();
                        sound(MenuSound.SUCCESS);
                        account.send("§cVocê deletou o clan.");
                        getPlayer().closeInventory();
                    }));
        }

        addItem(32, Item.of(Material.BARRIER, "§c§lSair do clan", "§7Clique para sair do clan.")
                .click(event -> {
                    if (clan.isLeader(account.getId())) {
                        account.send("§cTransfira a liderança ou delete o clan.");
                        sound(MenuSound.ERROR);
                        return;
                    }
                    clan.removeMember(account);
                    account.setClan(Constant.DEFAULT_ID);
                    sound(MenuSound.SUCCESS);
                    account.send("§cVocê saiu do clan.");
                    getPlayer().closeInventory();
                }));

        addCloseButton();
        display();
    }

    private String safeName(UUID id) {
        if (id == null) return "Desconhecido";
        Account a = Lands.getAccountController().of(id);
        return a != null ? a.getNickname() : id.toString().substring(0, 8);
    }
}
