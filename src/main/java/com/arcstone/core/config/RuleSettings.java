package com.arcstone.core.config;

import org.bukkit.configuration.file.FileConfiguration;

public final class RuleSettings {
    private final boolean protectionCapEnabled;
    private final int protectionMaxLevel;
    private final boolean sharpnessCapEnabled;
    private final int sharpnessMaxLevel;
    private final boolean fireAspectDisabled;
    private final boolean maceEnchantDisabled;

    private RuleSettings(
            boolean protectionCapEnabled,
            int protectionMaxLevel,
            boolean sharpnessCapEnabled,
            int sharpnessMaxLevel,
            boolean fireAspectDisabled,
            boolean maceEnchantDisabled
    ) {
        this.protectionCapEnabled = protectionCapEnabled;
        this.protectionMaxLevel = protectionMaxLevel;
        this.sharpnessCapEnabled = sharpnessCapEnabled;
        this.sharpnessMaxLevel = sharpnessMaxLevel;
        this.fireAspectDisabled = fireAspectDisabled;
        this.maceEnchantDisabled = maceEnchantDisabled;
    }

    public static RuleSettings fromConfig(FileConfiguration config) {
        boolean protectionEnabled = config.getBoolean("enchantment-rules.protection-cap.enabled", true);
        int configuredMax = config.getInt("enchantment-rules.protection-cap.max-level", 2);
        int clampedMax = Math.max(1, Math.min(2, configuredMax));

        boolean sharpnessEnabled = config.getBoolean("enchantment-rules.sharpness-cap.enabled", true);
        int configuredSharpnessMax = config.getInt("enchantment-rules.sharpness-cap.max-level", 4);
        int clampedSharpnessMax = Math.max(1, Math.min(4, configuredSharpnessMax));

        boolean disableFireAspect = config.getBoolean("enchantment-rules.disable-fire-aspect", true);
        boolean disableMaceEnchant = config.getBoolean("enchantment-rules.disable-mace-enchant", true);
        return new RuleSettings(
                protectionEnabled,
                clampedMax,
                sharpnessEnabled,
                clampedSharpnessMax,
                disableFireAspect,
                disableMaceEnchant
        );
    }

    public boolean isProtectionCapEnabled() {
        return protectionCapEnabled;
    }

    public int getProtectionMaxLevel() {
        return protectionMaxLevel;
    }

    public boolean isSharpnessCapEnabled() {
        return sharpnessCapEnabled;
    }

    public int getSharpnessMaxLevel() {
        return sharpnessMaxLevel;
    }

    public boolean isFireAspectDisabled() {
        return fireAspectDisabled;
    }

    public boolean isMaceEnchantDisabled() {
        return maceEnchantDisabled;
    }

    public boolean isOptionEnabled(ToggleOption option) {
        return switch (option) {
            case PROTECTION_CAP -> protectionCapEnabled;
            case SHARPNESS_CAP -> sharpnessCapEnabled;
            case FIRE_ASPECT -> fireAspectDisabled;
            case MACE_ENCHANT -> maceEnchantDisabled;
        };
    }
}
