package com.minecraft.lands.core.bukkit.api.hologram.type.server;

import com.minecraft.lands.core.bukkit.api.hologram.Hologram;
import com.minecraft.lands.core.bukkit.api.hologram.row.HologramRow;
import org.bukkit.Location;

import java.util.Iterator;
import java.util.List;

public class HologramServer extends Hologram {

    public HologramServer(String tag, Location location) {
        super(tag, location);
    }

    public HologramServer(String tag, Location location, long expiresAt) {
        super(tag, location, expiresAt);
    }

    @Override
    public synchronized void setText(List<String> lines) {
        getEntityIds().clear();
        if (getRows().isEmpty()) {
            Location loc = getLocation() == null ? null : getLocation().clone();
            if (loc == null) return;
            for (String line : lines) {
                getRows().add(new HologramRow(this, loc, line));
                loc = loc.clone().subtract(0, 0.25, 0);
            }
            getRows().forEach(row -> getViewers().forEach(row::spawn));
            return;
        }
        int diff = lines.size() - getRows().size();
        if (diff > 0) {
            int index = 0;
            for (HologramRow row : getRows()) row.setText(lines.get(index++));
            updateRows();
            int lastIndex = getRows().size() - 1;
            HologramRow lastRow = getRows().get(lastIndex);
            Location loc = lastRow.getLocation().clone().subtract(0, 0.25, 0);
            while (diff > 0) {
                HologramRow row = new HologramRow(this, loc, lines.get(index++));
                getRows().add(row);
                getViewers().forEach(row::spawn);
                loc = loc.clone().subtract(0, 0.25, 0);
                diff--;
            }
        } else {
            Iterator<HologramRow> rowIterator = getRows().iterator();
            for (int i = 0; rowIterator.hasNext(); i++) {
                HologramRow row = rowIterator.next();
                if (i < lines.size()) row.setText(lines.get(i));
                else { getViewers().forEach(row::despawn); rowIterator.remove(); }
            }
            updateRows();
        }
    }

    @Override
    public void updateRows() {
        getRows().forEach(row -> getViewers().forEach(row::update));
    }
}
