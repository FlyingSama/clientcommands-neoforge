package dev.xpple.betterconfig.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import dev.xpple.betterconfig.api.Config;
import dev.xpple.betterconfig.api.ModConfig;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Reimplementation of betterconfig's config management for the NeoForge port of clientcommands.
 * Reflectively manages {@code @Config} static fields on a config class: persistence to JSON,
 * temporary-value reset, custom setters and {@code onChange} callbacks.
 */
public final class ModConfigImpl<C> implements ModConfig<C> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final String modId;
    private final Class<?> configClass;
    private final Map<String, Field> configs = new LinkedHashMap<>();
    private final Map<String, Object> defaults = new LinkedHashMap<>();
    private final Path configFile;

    public ModConfigImpl(String modId, Class<?> configClass) {
        this.modId = modId;
        this.configClass = configClass;
        this.configFile = FabricLoader.getInstance().getConfigDir().resolve(modId).resolve("config.json");

        for (Field field : configClass.getDeclaredFields()) {
            if (!field.isAnnotationPresent(Config.class) || !Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            configs.put(field.getName(), field);
            try {
                defaults.put(field.getName(), field.get(null));
            } catch (IllegalAccessException e) {
                LOGGER.error("Failed to read default for config {}", field.getName(), e);
            }
        }

        load();
    }

    public String getModId() {
        return modId;
    }

    public Set<String> getConfigNames() {
        return configs.keySet();
    }

    public Field getField(String name) {
        return configs.get(name);
    }

    public boolean isReadOnly(String name) {
        Field field = configs.get(name);
        return field != null && field.getAnnotation(Config.class).readOnly();
    }

    public boolean isTemporary(String name) {
        Field field = configs.get(name);
        return field != null && field.getAnnotation(Config.class).temporary();
    }

    public Object get(String name) {
        Field field = configs.get(name);
        if (field == null) {
            return null;
        }
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    public Object getDefault(String name) {
        return defaults.get(name);
    }

    /** Resets a single config back to its default value (firing the setter/onChange). */
    public void reset(String name) {
        if (configs.containsKey(name)) {
            set(name, defaults.get(name));
        }
    }

    /**
     * Applies a new (already parsed) value to a config, honouring the custom setter and firing the
     * onChange callback. Persists afterwards for non-temporary values.
     */
    public void set(String name, Object value) {
        Field field = configs.get(name);
        if (field == null) {
            return;
        }
        Config annotation = field.getAnnotation(Config.class);
        try {
            Object oldValue = field.get(null);

            String setterName = annotation.setter().value();
            if (!setterName.isEmpty()) {
                // The custom setter reads its input from the field, so set it first.
                field.set(null, value);
                Method setter = configClass.getDeclaredMethod(setterName, field.getType());
                setter.setAccessible(true);
                setter.invoke(null, value);
            } else {
                field.set(null, value);
            }

            String onChange = annotation.onChange();
            if (!onChange.isEmpty()) {
                Object newValue = field.get(null);
                Method onChangeMethod = configClass.getDeclaredMethod(onChange, field.getType(), field.getType());
                onChangeMethod.setAccessible(true);
                onChangeMethod.invoke(null, oldValue, newValue);
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to set config {}", name, e);
        }

        if (!annotation.temporary()) {
            save();
        }
    }

    /**
     * Returns whether the config's {@code condition} method (if any) currently permits it.
     */
    public boolean isActive(String name) {
        Field field = configs.get(name);
        if (field == null) {
            return false;
        }
        String condition = field.getAnnotation(Config.class).condition();
        if (condition.isEmpty()) {
            return true;
        }
        try {
            Method conditionMethod = configClass.getDeclaredMethod(condition);
            conditionMethod.setAccessible(true);
            return (boolean) conditionMethod.invoke(null);
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    private void load() {
        if (!Files.exists(configFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(configFile)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                return;
            }
            JsonObject object = root.getAsJsonObject();
            for (Map.Entry<String, Field> entry : configs.entrySet()) {
                Field field = entry.getValue();
                if (field.getAnnotation(Config.class).temporary()) {
                    continue;
                }
                JsonElement element = object.get(entry.getKey());
                if (element == null) {
                    continue;
                }
                try {
                    field.set(null, GSON.fromJson(element, field.getGenericType()));
                } catch (RuntimeException | IllegalAccessException e) {
                    LOGGER.error("Failed to load config {}", entry.getKey(), e);
                }
            }
        } catch (IOException e) {
            LOGGER.error("Failed to read config file {}", configFile, e);
        }
    }

    @Override
    public void save() {
        JsonObject object = new JsonObject();
        for (Map.Entry<String, Field> entry : configs.entrySet()) {
            Field field = entry.getValue();
            if (field.getAnnotation(Config.class).temporary()) {
                continue;
            }
            try {
                object.add(entry.getKey(), GSON.toJsonTree(field.get(null), field.getGenericType()));
            } catch (IllegalAccessException e) {
                LOGGER.error("Failed to save config {}", entry.getKey(), e);
            }
        }
        try {
            Files.createDirectories(configFile.getParent());
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                GSON.toJson(object, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to write config file {}", configFile, e);
        }
    }

    @Override
    public void resetTemporaryConfigs() {
        for (Map.Entry<String, Field> entry : configs.entrySet()) {
            Field field = entry.getValue();
            if (!field.getAnnotation(Config.class).temporary()) {
                continue;
            }
            try {
                field.set(null, defaults.get(entry.getKey()));
            } catch (IllegalAccessException e) {
                LOGGER.error("Failed to reset temporary config {}", entry.getKey(), e);
            }
        }
    }
}
