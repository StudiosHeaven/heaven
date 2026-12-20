package com.minecraft.lands.core.bukkit.menu.server.collectible;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class CollectibleMenu extends Menu {

    public CollectibleMenu(Player player) {
        super(player, "Colecionáveis", 4);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
        String rank = account == null ? "?" : (account.getRank() == null ? "Membro" : account.getRank().getName());
        boolean vip = account != null && account.isVIP();

        addItem(10, Item.of(Material.NAME_TAG, "§aTags", "§7Exiba uma tag no chat e no tab.", "§7Seu rank: §f" + rank, "", "§eClique para ver detalhes!").click(e -> {
            sound(MenuSound.SUCCESS);
            if (account == null) return;
            close();
            account.send("§aSeu rank atual: §f" + rank + "§a. Use os menus de conta para gerenciar preferências.");
        }));

        addItem(12, Item.of(Material.FIREWORK, "§aEfeitos & Cosméticos", "§7Cosméticos visuais da sua conta.", "§7Status VIP: " + (vip ? "§aAtivo" : "§cInativo"), "", vip ? "§eDisponível para você!" : "§cDisponível para VIPs.").click(e -> {
            sound(MenuSound.SUCCESS);
            close();
            if (account != null) account.send(vip ? "§aVocê tem acesso aos cosméticos VIP. Novos itens serão exibidos aqui conforme liberados." : "§cAdquira VIP para desbloquear cosméticos.");
        }));

        addItem(14, Item.of(Material.BOOK, "§aPerfil", "§7Veja suas informações e estatísticas.", "", "§eClique para abrir!").click(e -> {
            sound(MenuSound.PAGINATED);
            close();
            if (account != null) account.send("§eUse §f/account §eou §f/stats §epara ver seu perfil e estatísticas.");
        }));

        addItem(16, Item.of(Material.CHEST, "§aColeção", "§7Sistema de colecionáveis da rede.", "§7Centraliza itens cosméticos e conquistas.", "", "§7Mais colecionáveis serão adicionados em breve."));

        addCloseButton();
        display();
    }
}
