package com.arcstone.core.config;

import org.bukkit.configuration.file.FileConfiguration;

public final class RuleSettings {
    private final boolean protectionCapEnabled;
    private final int protectionMaxLevel;
    private final boolean fireAspectDisabled;
    private final boolean maceEnchantDisabled;

    private RuleSettings(
            boolean protectionCapEnabled,
            int protectionMaxLevel,
            boolean fireAspectDisabled,
            boolean maceEnchantDisabled
    ) {
        this.protectionCapEnabled = protectionCapEnabled;
        this.protectionMaxLevel = protectionMaxLevel;
        this.fireAspectDisabled = fireAspectDisabled;
        this.maceEnchantDisabled = maceEnchantDisabled;
    }

    public static RuleSettings fromConfig(FileConfiguration config) {
        boolean protectionEnabled = config.getBoolean("enchantment-rules.protection-cap.enabled", true);
        int configuredMax = config.getInt("enchantment-rules.protection-cap.max-level", 2);
        int clampedMax = Math.max(1, Math.min(2, configuredMax));

        boolean disableFireAspect = config.getBoolean("enchantment-rules.disable-fire-aspect", true);
        boolean disableMaceEnchant = config.getBoolean("enchantment-rules.disable-mace-enchant", true);
        return new RuleSettings(protectionEnabled, clampedMax, disableFireAspect, disableMaceEnchant);
    }

    public boolean isProtectionCapEnabled() {
        return protectionCapEnabled;
    }

    public int getProtectionMaxLevel() {
        return protectionMaxLevel;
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
            case FIRE_ASPECT -> fireAspectDisabled;
            case MACE_ENCHANT -> maceEnchantDisabled;
        };
    }
}
