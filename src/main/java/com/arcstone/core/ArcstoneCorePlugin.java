package com.arcstone.core;

import com.arcstone.core.command.ArcstoneAdminCommand;
import com.arcstone.core.config.RuleSettings;
import com.arcstone.core.config.ToggleOption;
import com.arcstone.core.enchant.EnchantPolicySanitizer;
import com.arcstone.core.gui.AdminToggleGui;
import com.arcstone.core.listener.AdminGuiListener;
import com.arcstone.core.listener.EnchantRuleListener;
import com.arcstone.core.listener.InventorySanitizationListener;
import com.arcstone.core.listener.MendingRarityListener;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArcstoneCorePlugin extends JavaPlugin {
    private RuleSettings ruleSettings;
    private AdminToggleGui adminToggleGui;
    private EnchantPolicySanitizer enchantPolicySanitizer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadPluginSettings();
        enchantPolicySanitizer = new EnchantPolicySanitizer();

        adminToggleGui = new AdminToggleGui(this);

        InventorySanitizationListener inventorySanitizationListener = new InventorySanitizationListener(this, enchantPolicySanitizer);
        getServer().getPluginManager().registerEvents(new EnchantRuleListener(this, enchantPolicySanitizer), this);
        getServer().getPluginManager().registerEvents(new MendingRarityListener(this), this);
        getServer().getPluginManager().registerEvents(new AdminGuiListener(this, adminToggleGui), this);
        getServer().getPluginManager().registerEvents(inventorySanitizationListener, this);

        // Periodic sweep catches illegal items from uncommon acquisition paths.
        getServer().getScheduler().runTaskTimer(this, inventorySanitizationListener::sanitizeOnlinePlayers, 100L, 100L);

        ArcstoneAdminCommand commandHandler = new ArcstoneAdminCommand(this, adminToggleGui);
        PluginCommand mainCommand = getCommand("arcstonecore");
        if (mainCommand == null) {
            getLogger().severe("Command 'arcstonecore' is missing in plugin.yml. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        mainCommand.setExecutor(commandHandler);
        mainCommand.setTabCompleter(commandHandler);
    }

    public void reloadPluginSettings() {
        reloadConfig();
        ruleSettings = RuleSettings.fromConfig(getConfig());
    }

    public RuleSettings getRuleSettings() {
        return ruleSettings;
    }

    public void setOption(ToggleOption option, boolean enabled) {
        getConfig().set(option.getConfigPath(), enabled);
        saveConfig();
        reloadPluginSettings();
    }

    public boolean isOptionEnabled(ToggleOption option) {
        return ruleSettings.isOptionEnabled(option);
    }

    public String getGuiTitle() {
        String rawTitle = getConfig().getString("gui.title", "&8Arcstone Enchant Rules");
        return ChatColor.translateAlternateColorCodes('&', rawTitle);
    }
}
