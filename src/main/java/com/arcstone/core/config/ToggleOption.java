package com.arcstone.core.config;

import java.util.Locale;

public enum ToggleOption {
    PROTECTION_CAP("enchantment-rules.protection-cap.enabled", "Protection cap"),
    SHARPNESS_CAP("enchantment-rules.sharpness-cap.enabled", "Sharpness cap"),
    FIRE_ASPECT("enchantment-rules.disable-fire-aspect", "Fire Aspect"),
    MACE_ENCHANT("enchantment-rules.disable-mace-enchant", "Mace enchant"),
    VILLAGER_MENDING_RARITY("loot-rules.mending-villager.enabled", "Villager mending rarity"),
    FISHING_MENDING_RARITY("loot-rules.mending-fishing.enabled", "Fishing mending rarity");

    private final String configPath;
    private final String displayName;

    ToggleOption(String configPath, String displayName) {
        this.configPath = configPath;
        this.displayName = displayName;
    }

    public String getConfigPath() {
        return configPath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ToggleOption fromInput(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.toLowerCase(Locale.ROOT).replace('_', '-');
        return switch (normalized) {
            case "protection", "protection-cap", "prot", "protectioncap" -> PROTECTION_CAP;
            case "sharpness", "sharpness-cap", "sharp", "sharpnesscap" -> SHARPNESS_CAP;
            case "fire", "fire-aspect", "fireaspect" -> FIRE_ASPECT;
            case "mace", "mace-enchant", "maceenchant" -> MACE_ENCHANT;
            case "villager-mending", "villagermending", "villager", "mending-villager" -> VILLAGER_MENDING_RARITY;
            case "fishing-mending", "fishingmending", "fishing", "mending-fishing" -> FISHING_MENDING_RARITY;
            default -> null;
        };
    }
}
