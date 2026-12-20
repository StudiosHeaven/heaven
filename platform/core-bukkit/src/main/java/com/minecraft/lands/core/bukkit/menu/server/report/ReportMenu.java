package com.minecraft.lands.core.bukkit.menu.server.report;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.item.Item;
import com.minecraft.lands.core.api.report.Report;
import com.minecraft.lands.core.api.report.context.ReportContext;
import com.minecraft.lands.core.bukkit.api.menu.Menu;
import com.minecraft.lands.core.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ReportMenu extends Menu {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM HH:mm");

    public ReportMenu(Player player, Menu last) {
        super(player, "Reports", last, 6);
    }

    public ReportMenu(Player player) {
        this(player, null);
    }

    @Override
    public void handle() {
        clear();
        Account account = Lands.getAccountController().of(getPlayer().getUniqueId());
        if (account == null) { getPlayer().closeInventory(); return; }

        List<Report> reports = Lands.getReportData().list();
        if (reports == null) reports = new ArrayList<>();
        reports.removeIf(Report::hasExpired);

        if (reports.isEmpty()) {
            addItem(22, Item.of(Material.BOOK, "§aNenhum report pendente", "§7Tudo limpo por aqui."));
            addCloseButton();
            display();
            return;
        }

        int slot = 10;
        for (Report report : reports) {
            if (slot >= 44) break;
            if (slot % 9 == 0 || slot % 9 == 8) slot++;
            if (slot >= 44) break;

            String reported = report.getTargetName();
            UUID targetId = report.getTarget();
            String date = SDF.format(new Date(report.getCreatedAt()));
            int count = report.getContexts() == null ? 0 : report.getContexts().size();
            String reason = lastReason(report);

            addItem(slot++, Item.of(Material.PAPER, "§eReport: §f" + reported,
                    "§fMotivo (último): §7" + reason,
                    "§fDenúncias: §7" + count,
                    "§fData: §7" + date,
                    "§fOnline: " + (Bukkit.getPlayer(targetId) != null ? "§asim" : "§cnão"),
                    "",
                    "§eClique esquerdo: §7teleportar (se online)",
                    "§cClique direito: §7remover report")
                    .click(event -> {
                        if (event.isRightClick()) {
                            report.delete();
                            account.send("§aReport removido.");
                            sound(MenuSound.SUCCESS);
                            handle();
                            return;
                        }
                        Player tp = Bukkit.getPlayer(targetId);
                        if (tp == null) {
                            account.send("§cO jogador reportado não está online.");
                            sound(MenuSound.ERROR);
                            return;
                        }
                        getPlayer().teleport(tp.getLocation());
                        account.send("§aTeleportado até §f" + reported + "§a.");
                        sound(MenuSound.SUCCESS);
                    }));
        }

        addItem(49, Item.of(Material.BARRIER, "§c§lLimpar reports", "§7Remove todos os reports pendentes.")
                .click(event -> {
                    for (Report r : new ArrayList<>(Lands.getReportData().list())) {
                        r.delete();
                    }
                    account.send("§aTodos os reports foram limpos.");
                    sound(MenuSound.SUCCESS);
                    handle();
                }));

        addCloseButton();
        display();
    }

    private String lastReason(Report report) {
        if (report.getContexts() == null || report.getContexts().isEmpty()) return "Não informado";
        ReportContext last = null;
        for (ReportContext ctx : report.getContexts()) {
            if (last == null || ctx.getTimestamp() > last.getTimestamp()) last = ctx;
        }
        return last != null && last.getReason() != null ? last.getReason() : "Não informado";
    }
}
