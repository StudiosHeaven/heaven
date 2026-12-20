package com.minecraft.lands.core.server.payload.whitelist;

import com.minecraft.lands.core.account.context.objects.rank.type.RankType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ServerWhitelist {

    private boolean enabled;
    private Set<String> ranks = new HashSet<>();
    private List<String> players = new ArrayList<>();

    public boolean hasRank(RankType rankType) {
        return rankType != null && ranks != null && ranks.contains(rankType.name());
    }

    public void addRank(RankType rankType) {
        if (rankType == null) return;
        if (ranks == null) ranks = new HashSet<>();
        ranks.add(rankType.name());
    }

    public void removeRank(RankType rankType) {
        if (rankType == null || ranks == null) return;
        ranks.remove(rankType.name());
    }

    public boolean hasPlayer(String name) {
        if (name == null || players == null) return false;
        String needle = name.toLowerCase();
        for (String p : players) {
            if (p != null && p.equalsIgnoreCase(needle)) return true;
        }
        return false;
    }

    public List<String> getPlayers() {
        if (players == null) players = new ArrayList<>();
        return players;
    }

    public Set<String> getRanks() {
        if (ranks == null) ranks = new HashSet<>();
        return ranks;
    }
}
