package com.minecraft.lands.core.season;

import com.minecraft.lands.core.Lands;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Getter
public class Season {

    private int id;
    private String name;

    private LocalDateTime startTime, endTime;

    private Map<String, Object> properties;

    private boolean finished;

    protected Season() {
        this.properties = new HashMap<>();
    }

    public Season(int id, String name, LocalDateTime startTime, LocalDateTime endTime, Map<String, Object> properties, boolean finished) {
        this.id = id;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.properties = properties == null ? new HashMap<>() : new HashMap<>(properties);
        this.finished = finished;
    }

    public Season(int id, String name, LocalDateTime endTime) {
        this.id = id;
        this.name = name;
        this.startTime = LocalDateTime.now();
        this.endTime = endTime;

        this.properties = new HashMap<>();
        this.finished = false;
    }

    protected void save(String... fields) {
        for (String field : fields) {
            Lands.getSeasonData().update(this, field);
        }
    }

    /* Boolean */
    public boolean isActive() {
        return !finished && endTime != null && LocalDateTime.now().isBefore(endTime);
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
        save("finished");
    }

    /* Properties */
    public Object getProperty(String field) {
        if (field == null || properties == null) return null;
        return properties.get(field.toLowerCase());
    }

    public void setProperty(String field, Object value) {
        if (field == null) return;
        if (properties == null) properties = new HashMap<>();
        properties.put(field.toLowerCase(), value);
        save("properties");
    }

    public void removeProperty(String field) {
        if (field == null || properties == null) return;
        properties.remove(field.toLowerCase());
        save("properties");
    }

    public static Season loadFromStore() {
        if (Lands.getSeasonData() == null) return null;
        Season season = Lands.getSeasonData().load();
        if (season == null) {
            season = new Season(1, "Temporada 1", LocalDateTime.now().plusMonths(3));
            Lands.getSeasonData().save(season);
        }
        return season;
    }
}
