package com.minecraft.lands.core.bukkit.menu.server.party;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.api.party.Party;
import com.minecraft.lands.core.api.party.member.PartyMember;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class PartyMenu extends Menu {

    public PartyMenu(Player player, Menu last) {
        super(player, "Party", last, 4);
    }

    public PartyMenu(Player player) {
        this(player, null);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
        if (account == null) {
            getPlayer().closeInventory();
            return;
        }

        Party party = account.getParty();
        if (party == null) {
            addItem(13, Item.of(Material.PAPER, "§c§lSem party",
                    "§7Você não está em uma party.",
                    "§7Use §f/party criar <tipo>§7 para criar."));
            addCloseButton();
            display();
            return;
        }

        addItem(4, Item.of(Material.CAKE, "§a§lSua Party",
                "§fLíder: §7" + safeName(party.getAuthorId()),
                "§fTipo: §7" + party.getType().getName(),
                "§fMembros: §7" + party.getMembers().size(),
                "",
                "§eGerencie sua party com /party."));

        int slot = 19;
        for (PartyMember member : party.getMembers()) {
            if (slot > 25) break;
            Account target = member.getAccount();
            String name = target != null ? target.getNickname() : member.getId().toString().substring(0, 8);
            boolean leader = member.getId().equals(party.getAuthorId());
            boolean online = target != null && target.isOnline();
            addItem(slot++, Item.of(Material.SKULL_ITEM, (online ? "§a" : "§c") + name,
                    "§fCargo: §7" + (leader ? "Líder" : "Membro"),
                    "§fStatus: " + (online ? "§aOnline" : "§cOffline"),
                    "",
                    "§eClique para ver opções")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        if (account.getId().equals(party.getAuthorId()) && !member.getId().equals(account.getId())) {
                            Account victim = Lands.getAccountController().of(member.getId());
                            if (victim != null) {
                                party.kick(victim);
                                account.send("§aVocê expulsou " + victim.getNickname() + " da party.");
                            } else {
                                party.getMembers().removeIf(m -> m.getId().equals(member.getId()));
                                party.save();
                                account.send("§aMembro removido da party.");
                            }
                            handle();
                        }
                    }));
        }

        if (account.getId().equals(party.getAuthorId())) {
            addItem(30, Item.of(Material.TNT, "§c§lAcabar party", "§7Clique para desfazer/acabar sua party.")
                    .click(event -> {
                        party.disband();
                        sound(MenuSound.SUCCESS);
                        account.send("§cVocê desfez a party.");
                        handle();
                    }));
        }

        addItem(32, Item.of(Material.BARRIER, "§c§lSair da party", "§7Clique para sair da party.")
                .click(event -> {
                    if (account.getId().equals(party.getAuthorId())) {
                        party.disband();
                        account.send("§cVocê desfez a party.");
                    } else {
                        party.remove(account);
                    }
                    sound(MenuSound.SUCCESS);
                    handle();
                }));

        addCloseButton();
        display();
    }

    private String safeName(java.util.UUID id) {
        Account a = Lands.getAccountController().of(id);
        return a != null ? a.getNickname() : id.toString().substring(0, 8);
    }
}
