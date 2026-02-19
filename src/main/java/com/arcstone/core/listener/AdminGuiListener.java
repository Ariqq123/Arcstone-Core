package com.arcstone.core.listener;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.ToggleOption;
import com.arcstone.core.gui.AdminToggleGui;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public final class AdminGuiListener implements Listener {
    private final ArcstoneCorePlugin plugin;
    private final AdminToggleGui adminToggleGui;

    public AdminGuiListener(ArcstoneCorePlugin plugin, AdminToggleGui adminToggleGui) {
        this.plugin = plugin;
        this.adminToggleGui = adminToggleGui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (!adminToggleGui.isAdminInventory(topInventory)) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        event.setCancelled(true);

        if (!player.hasPermission("arcstonecore.admin")) {
            player.closeInventory();
            player.sendMessage(ChatColor.RED + "You do not have permission to use this menu.");
            return;
        }

        if (event.getRawSlot() < 0 || event.getRawSlot() >= topInventory.getSize()) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == AdminToggleGui.SLOT_RELOAD) {
            plugin.reloadPluginSettings();
            adminToggleGui.render(topInventory);
            player.sendMessage(ChatColor.GREEN + "ArcstoneCore config reloaded.");
            return;
        }

        ToggleOption option = adminToggleGui.getOptionBySlot(slot);
        if (option == null) {
            return;
        }

        boolean newValue = !plugin.isOptionEnabled(option);
        plugin.setOption(option, newValue);
        adminToggleGui.render(topInventory);

        player.sendMessage(
                ChatColor.YELLOW
                        + option.getDisplayName()
                        + ChatColor.GRAY
                        + " is now "
                        + (newValue ? ChatColor.GREEN + "ENABLED" : ChatColor.RED + "DISABLED")
                        + ChatColor.GRAY
                        + "."
        );
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (adminToggleGui.isAdminInventory(event.getView().getTopInventory())) {
            event.setCancelled(true);
        }
    }
}
