package com.easyattribute.config;

import com.easyattribute.EasyAttributeClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** JSON config stored at .minecraft/config/easyattribute.json. Saved on every change. */
public final class EasyAttributeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("easyattribute.json");
    private static EasyAttributeConfig instance;

    public boolean showNotifications = true;
    public List<SwapCombo> combos = new ArrayList<>();

    public static EasyAttributeConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        EasyAttributeConfig loaded = null;
        boolean needsSave = false;

        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(reader, EasyAttributeConfig.class);
            } catch (IOException | JsonParseException e) {
                EasyAttributeClient.LOGGER.error("Could not read config, backing it up and using defaults", e);
                try {
                    Files.move(PATH, PATH.resolveSibling("easyattribute.json.bak"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                    // nothing more we can do
                }
            }
        }

        if (loaded == null) {
            loaded = defaults();
            needsSave = true;
        }
        loaded.sanitize();
        instance = loaded;
        if (needsSave) {
            save();
        }
    }

    public static void save() {
        if (instance == null) {
            return;
        }
        try {
            Path tmp = PATH.resolveSibling("easyattribute.json.tmp");
            Files.writeString(tmp, GSON.toJson(instance), StandardCharsets.UTF_8);
            Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            EasyAttributeClient.LOGGER.error("Could not save config", e);
        }
    }

    private static EasyAttributeConfig defaults() {
        EasyAttributeConfig cfg = new EasyAttributeConfig();
        cfg.combos.add(new SwapCombo(1, 9, GLFW.GLFW_KEY_G, true));
        cfg.combos.add(new SwapCombo(2, 8, GLFW.GLFW_KEY_H, true));
        cfg.combos.add(new SwapCombo(3, 7, GLFW.GLFW_KEY_J, true));
        cfg.combos.add(new SwapCombo(4, 6, GLFW.GLFW_KEY_K, true));
        return cfg;
    }

    /** Repairs hand-edited or corrupt values so the rest of the mod can trust the data. */
    private void sanitize() {
        if (combos == null) {
            combos = new ArrayList<>();
        }
        combos.removeIf(Objects::isNull);
        Set<Integer> usedKeys = new HashSet<>();
        for (SwapCombo c : combos) {
            c.slotA = clampSlot(c.slotA);
            c.slotB = clampSlot(c.slotB);
            if (c.slotA == c.slotB) {
                c.slotB = c.slotA == 9 ? 1 : c.slotA + 1;
            }
            if (c.keyCode < GLFW.GLFW_KEY_SPACE || c.keyCode > GLFW.GLFW_KEY_LAST) {
                c.keyCode = -1;
            }
            if (c.keyCode != -1 && !usedKeys.add(c.keyCode)) {
                c.keyCode = -1; // duplicate key: first combination keeps it
            }
        }
    }

    private static int clampSlot(int slot) {
        return Math.max(1, Math.min(9, slot));
    }
}
