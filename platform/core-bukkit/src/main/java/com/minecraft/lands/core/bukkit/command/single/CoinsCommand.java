package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.member.Member;
import com.minecraft.lands.core.util.Util;

import java.util.List;

public class CoinsCommand implements CommandInheritor {

    @Command(name = "coins", aliases = {"coin", "moedas", "saldo", "money"})
    public void coins(BukkitCommandContext context) {
        Account account = context.getAccount();
        List<Member> members = Lands.getMemberController().list(Member.class, m -> m != null && m.getId().equals(account.getId()));
        int coins = members.isEmpty() ? 0 : members.get(0).getCoins();
        account.send("§6Seu saldo: §e" + Util.formatNumber(coins) + " coins§6.");
        account.send("§7Ganhe coins jogando partidas e use nas lojas do servidor.");
    }
}
