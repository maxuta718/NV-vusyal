package dev.nebulavisuals.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NebulaModuleManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken>() {}.getType();

    private static final Map<String, List<ModuleEntry>> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, ModuleEntry> BY_NAME = new LinkedHashMap<>();
    private static boolean loaded = false;

    private NebulaModuleManager() {}

    public static void init() {
        if (loaded) return;
        loaded = true;

        register("Visuals", "ESP", false);
        register("Visuals", "Jump Circle", true);
        register("Visuals", "Trails", true);
        register("Visuals", "Hud", true);
        register("Visuals", "Keystrokes", true);
        register("Visuals", "Arrows", false);
        register("Visuals", "Item ESP", false);
        register("Visuals", "Item Physics", false);
        register("Visuals", "Particles", true);
        register("Visuals", "Shield", true);

        register("Utils", "FPS Boost", true);
        register("Utils", "Ping Overlay", true);

        register("World", "Fullbright", false);
        register("World", "Time Changer", false);

        register("Cosmetics", "Watermark", true);
        register("Cosmetics", "Cape", false);

        loadConfig();
    }

    private static void register(String category, String name, boolean defaultEnabled) {
        ModuleEntry entry = new ModuleEntry(name, defaultEnabled);
        CATEGORIES.computeIfAbsent(category, k -> new ArrayList<>()).add(entry);
        BY_NAME.put(name, entry);
    }

    public static Map<String, List<ModuleEntry>> getCategories() {
        init();
        return CATEGORIES;
    }

    public static List<ModuleEntry> getModules(String category) {
        init();
        return CATEGORIES.getOrDefault(category, List.of());
    }

    public static boolean isEnabled(String name) {
        init();
        ModuleEntry entry = BY_NAME.get(name);
        return entry != null && entry.enabled;
    }

    public static void toggle(String name) {
        init();
        ModuleEntry entry = BY_NAME.get(name);
        if (entry != null) {
            entry.enabled = !entry.enabled;
            saveConfig();
        }
    }

    public static void loadConfig() {
        Path path = configPath();
        if (!Files.exists(path)) return;
        try (Reader reader = Files.newBufferedReader(path)) {
            Map<String, Boolean> saved = GSON.fromJson(reader, MAP_TYPE);
            if (saved == null) return;
            for (Map.Entry<String, Boolean> e : saved.entrySet()) {
                ModuleEntry entry = BY_NAME.get(e.getKey());
                if (entry != null && e.getValue() != null) {
                    entry.enabled = e.getValue();
                }
            }
        } catch (Exception ignored) {
            // Битый конфиг не должен ронять клиент
        }
    }

    public static void saveConfig() {
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            Map<String, Boolean> out = new LinkedHashMap<>();
            for (Map.Entry<String, ModuleEntry> e : BY_NAME.entrySet()) {
                out.put(e.getKey(), e.getValue().enabled);
            }
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(out, writer);
            }
        } catch (Exception ignored) {
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulavisuals.json");
    }

    public static final class ModuleEntry {
        public final String name;
        public boolean enabled;

        public ModuleEntry(String name, boolean enabled) {
            this.name = name;
            this.enabled = enabled;
        }
    }
}