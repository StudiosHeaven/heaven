package com.minecraft.lands.core.backend.data.list.server;

import com.google.gson.JsonObject;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.DocumentRepository;
import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.season.Season;
import com.minecraft.lands.core.util.list.JsonUtil;
import lombok.RequiredArgsConstructor;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class SeasonData {

    private final DocumentStore store;

    private DocumentRepository collection() {
        return store.collection(Constant.STORAGE_SEASON_COLLECTION);
    }

    public Season save(Season season) {
        if (season == null) return null;
        DocumentRepository collection = collection();
        String key = String.valueOf(season.getId());
        JsonObject existing = collection.find(key);
        if (existing == null) {
            JsonObject json = JsonUtil.jsonTree(season);
            json.addProperty("id", season.getId());
            if (!collection.insert(json)) {
                JsonObject after = collection.find(key);
                return after == null ? season : Lands.GSON.fromJson(after, Season.class);
            }
            return season;
        }
        return Lands.GSON.fromJson(existing, Season.class);
    }

    public void update(Season season, String field) {
        if (season == null || field == null || field.isEmpty()) return;
        try {
            DocumentRepository collection = collection();
            String key = String.valueOf(season.getId());
            JsonObject data = collection.find(key);
            if (data == null) {
                save(season);
                data = collection.find(key);
                if (data == null) return;
            }
            JsonObject tree = JsonUtil.jsonTree(season);
            if (!tree.has(field)) {
                Lands.getLogger().warning("[Season-Update] Campo desconhecido: " + field);
                return;
            }
            collection.update(key, field, tree.get(field));
        } catch (Exception e) {
            Lands.getLogger().severe("[Season-Update] Não foi possível atualizar o campo \"" + field + "\" da temporada " + season.getName() + "!");
            e.printStackTrace();
        }
    }

    public Season load() {
        List<Season> seasons = list();
        return seasons.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isFinished())
                .max(Comparator.comparingInt(Season::getId))
                .orElseGet(() -> seasons.stream().filter(Objects::nonNull).max(Comparator.comparingInt(Season::getId)).orElse(null));
    }

    public Season of(int id) {
        JsonObject doc = collection().find(String.valueOf(id));
        return doc == null ? null : Lands.GSON.fromJson(doc, Season.class);
    }

    public List<Season> list() {
        return collection().all().stream()
                .map(doc -> {
                    try { return Lands.GSON.fromJson(doc, Season.class); }
                    catch (Exception e) { Lands.getLogger().warning("[Season-Load] Registro inválido ignorado: " + e.getMessage()); return null; }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
