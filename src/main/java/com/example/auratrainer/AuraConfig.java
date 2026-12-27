package com.example.auratrainer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class AuraConfig {
    private static final Logger LOGGER = LogManager.getLogger("AuraTrainer");

    public static final Option CPS = new Option("cps", "CPS", 1F, 20F, 1F, 13F, 0);
    public static final Option RANGE = new Option("range", "Range", 1F, 6F, 0.1F, 4F, 1);
    public static final Option MISS_CHANCE = new Option("missChance", "Miss Chance", 0F, 50F, 1F, 0F, 0);
    public static final Option YAW_OFFSET = new Option("yawOffset", "Yaw Offset", 1F, 10F, 0.5F, 5F, 1);
    public static final Option PITCH_OFFSET = new Option("pitchOffset", "Pitch Offset", 0.5F, 6F, 0.5F, 2.5F, 1);
    public static final Option SMOOTHING = new Option("smoothing", "Smoothing", 0.05F, 1.0F, 0.05F, 1.0F, 2);
    public static final Option MAX_YAW_STEP = new Option("maxYawStep", "Max Yaw Step", 2F, 20F, 0.5F, 20F, 1);
    public static final Option MAX_PITCH_STEP = new Option("maxPitchStep", "Max Pitch Step", 1F, 20F, 0.5F, 20F, 1);

    static final Option[] OPTIONS = {
            CPS, RANGE, MISS_CHANCE, YAW_OFFSET, PITCH_OFFSET, SMOOTHING, MAX_YAW_STEP, MAX_PITCH_STEP
    };

    public static volatile boolean enabled = false;
    public static volatile boolean showHud = true;
    /** true = variable click intervals with the same configured average CPS */
    public static volatile boolean inconsistentCps = false;

    private static Path file;

    private AuraConfig() {
    }

    public static void load(Path configDir) {
        file = configDir.resolve("killaura_settings.properties");
        enabled = false;
        if (!Files.exists(file)) {
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Cannot read settings", e);
            return;
        }
        boolean migrateAimSettings = !properties.containsKey("configVersion");
        for (Option option : OPTIONS) {
            String raw = properties.getProperty(option.key);
            if (raw != null) {
                try {
                    option.set(Float.parseFloat(raw.trim()));
                } catch (NumberFormatException e) {
                    LOGGER.warn("Bad value for {}: {}", option.key, raw);
                }
            }
        }
        showHud = Boolean.parseBoolean(properties.getProperty("showHud", "true"));
        inconsistentCps = Boolean.parseBoolean(properties.getProperty("inconsistentCps", "false"));
        // Миграция старого конфига: старые значения сглаживания и шага
        // иначе продолжили бы ограничивать скорость после обновления.
        if (migrateAimSettings) {
            SMOOTHING.set(1.0F);
            MAX_YAW_STEP.set(20.0F);
            MAX_PITCH_STEP.set(20.0F);
            MISS_CHANCE.set(0.0F);
            save();
        }
    }

    public static void save() {
        if (file == null) {
            return;
        }
        Properties properties = new Properties();
        for (Option option : OPTIONS) {
            properties.setProperty(option.key, option.format());
        }
        properties.setProperty("showHud", Boolean.toString(showHud));
        properties.setProperty("inconsistentCps", Boolean.toString(inconsistentCps));
        properties.setProperty("configVersion", "2");
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                properties.store(writer, "Aura Trainer");
            }
        } catch (IOException e) {
            LOGGER.warn("Cannot save settings", e);
        }
    }

    public static void resetToDefaults() {
        for (Option option : OPTIONS) {
            option.set(option.defaultValue);
        }
        showHud = true;
        inconsistentCps = false;
    }

    public static final class Option {
        private final String key;
        private final String label;
        private final float min;
        private final float max;
        private final float step;
        private final float defaultValue;
        private final int decimals;
        private volatile float value;

        private Option(String key, String label, float min, float max, float step, float defaultValue, int decimals) {
            this.key = key;
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.defaultValue = defaultValue;
            this.decimals = decimals;
            this.value = defaultValue;
        }

        public float get() {
            return value;
        }

        public void set(float newValue) {
            if (Float.isNaN(newValue)) {
                return;
            }
            float snapped = min + Math.round((newValue - min) / step) * step;
            value = Math.max(min, Math.min(max, snapped));
        }

        float getFraction() {
            return (value - min) / (max - min);
        }

        void setFraction(float fraction) {
            set(min + fraction * (max - min));
        }

        String getLabel() {
            return label;
        }

        String format() {
            return String.format(Locale.ROOT, "%." + decimals + "f", value);
        }
    }
}
