package dev.netheritecount;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Config {
    public enum Unit { INGOTS, DEBRIS }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public Unit unit = Unit.INGOTS;
    public List<String> titleKeywords = new ArrayList<>(List.of("trade"));
    public boolean showEverywhere = false;
    public boolean splitSides = true;
    public boolean youAreLeft = true;

    private transient Path path;

    public static Config load(Path path) {
        Config c = null;
        try {
            if (Files.exists(path)) c = GSON.fromJson(Files.readString(path), Config.class);
        } catch (Exception e) {
            NetheriteCountClient.LOG.warn("Couldn't read {}, using defaults", path, e);
        }
        if (c == null) c = new Config();
        if (c.unit == null) c.unit = Unit.INGOTS;
        if (c.titleKeywords == null) c.titleKeywords = new ArrayList<>(List.of("trade"));
        c.path = path;
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this));
        } catch (Exception e) {
            NetheriteCountClient.LOG.warn("Couldn't save {}", path, e);
        }
    }

    public boolean titleMatches(String title) {
        String t = title.toLowerCase();
        for (String k : titleKeywords) {
            if (!k.isBlank() && t.contains(k.toLowerCase())) return true;
        }
        return false;
    }
}
