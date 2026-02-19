package com.arcstone.core.listener;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.RuleSettings;
import com.arcstone.core.enchant.EnchantPolicySanitizer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class InventorySanitizationListener implements Listener {
    private final ArcstoneCorePlugin plugin;
    private final EnchantPolicySanitizer sanitizer;

    public InventorySanitizationListener(ArcstoneCorePlugin plugin, EnchantPolicySanitizer sanitizer) {
        this.plugin = plugin;
        this.sanitizer = sanitizer;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        sanitizePlayerInventory(event.getPlayer());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            plugin.getServer().getScheduler().runTask(plugin, () -> sanitizePlayerInventory(player));
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            plugin.getServer().getScheduler().runTask(plugin, () -> sanitizePlayerInventory(player));
        }
    }

    @EventHandler
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        RuleSettings settings = plugin.getRuleSettings();
        ItemStack original = event.getItem().getItemStack();
        ItemStack sanitized = sanitizer.sanitize(original, settings);
        if (sanitized != original) {
            event.getItem().setItemStack(sanitized);
        }
    }

    public void sanitizeOnlinePlayers() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            sanitizePlayerInventory(player);
        }
    }

    public void sanitizePlayerInventory(Player player) {
        RuleSettings settings = plugin.getRuleSettings();
        PlayerInventory inventory = player.getInventory();
        int size = inventory.getSize();

        for (int slot = 0; slot < size; slot++) {
            ItemStack current = inventory.getItem(slot);
            ItemStack sanitized = sanitizer.sanitize(current, settings);
            if (sanitized != current) {
                inventory.setItem(slot, sanitized);
            }
        }
    }
}
