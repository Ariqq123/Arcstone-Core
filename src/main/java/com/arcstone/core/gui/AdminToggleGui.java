package com.arcstone.core.gui;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.RuleSettings;
import com.arcstone.core.config.ToggleOption;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AdminToggleGui {
    public static final int SLOT_PROTECTION = 10;
    public static final int SLOT_SHARPNESS = 12;
    public static final int SLOT_FIRE_ASPECT = 14;
    public static final int SLOT_MACE = 16;
    public static final int SLOT_VILLAGER_MENDING = 20;
    public static final int SLOT_FISHING_MENDING = 22;
    public static final int SLOT_RELOAD = 24;

    private final ArcstoneCorePlugin plugin;

    public AdminToggleGui(ArcstoneCorePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        AdminGuiHolder holder = new AdminGuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, 27, plugin.getGuiTitle());
        holder.setInventory(inventory);
        render(inventory);
        player.openInventory(inventory);
    }

    public boolean isAdminInventory(Inventory inventory) {
        return inventory != null && inventory.getHolder() instanceof AdminGuiHolder;
    }

    public void render(Inventory inventory) {
        RuleSettings settings = plugin.getRuleSettings();

        ItemStack filler = buildItem(Material.GRAY_STAINED_GLASS_PANE, "&7", List.of());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }

        inventory.setItem(
                SLOT_PROTECTION,
                buildToggleItem(
                        Material.DIAMOND_CHESTPLATE,
                        "&bProtection cap max II",
                        settings.isProtectionCapEnabled(),
                        "Limits Protection to level II."
                )
        );
        inventory.setItem(
                SLOT_SHARPNESS,
                buildToggleItem(
                        Material.DIAMOND_SWORD,
                        "&fSharpness cap max IV",
                        settings.isSharpnessCapEnabled(),
                        "Limits Sharpness to level IV."
                )
        );
        inventory.setItem(
                SLOT_FIRE_ASPECT,
                buildToggleItem(
                        Material.FIRE_CHARGE,
                        "&6Disable Fire Aspect",
                        settings.isFireAspectDisabled(),
                        "Blocks Fire Aspect from enchant table and anvil."
                )
        );

        Material maceIcon = Material.matchMaterial("MACE");
        if (maceIcon == null) {
            maceIcon = Material.NETHERITE_AXE;
        }
        inventory.setItem(
                SLOT_MACE,
                buildToggleItem(
                        maceIcon,
                        "&cDisable mace enchant",
                        settings.isMaceEnchantDisabled(),
                        "Stops new enchantments from being added to mace."
                )
        );
        inventory.setItem(
                SLOT_VILLAGER_MENDING,
                buildToggleItem(
                        Material.EMERALD,
                        "&aVillager mending rarity",
                        settings.isVillagerMendingRarityEnabled(),
                        "Mending trade keep chance: " + toPercent(settings.getVillagerMendingKeepChance())
                )
        );
        inventory.setItem(
                SLOT_FISHING_MENDING,
                buildToggleItem(
                        Material.FISHING_ROD,
                        "&3Fishing mending rarity",
                        settings.isFishingMendingRarityEnabled(),
                        "Mending loot keep chance: " + toPercent(settings.getFishingMendingKeepChance())
                )
        );

        inventory.setItem(
                SLOT_RELOAD,
                buildItem(
                        Material.COMPARATOR,
                        "&aReload plugin config",
                        List.of("&7Reloads config.yml from disk.")
                )
        );
    }

    public ToggleOption getOptionBySlot(int slot) {
        return switch (slot) {
            case SLOT_PROTECTION -> ToggleOption.PROTECTION_CAP;
            case SLOT_SHARPNESS -> ToggleOption.SHARPNESS_CAP;
            case SLOT_FIRE_ASPECT -> ToggleOption.FIRE_ASPECT;
            case SLOT_MACE -> ToggleOption.MACE_ENCHANT;
            case SLOT_VILLAGER_MENDING -> ToggleOption.VILLAGER_MENDING_RARITY;
            case SLOT_FISHING_MENDING -> ToggleOption.FISHING_MENDING_RARITY;
            default -> null;
        };
    }

    private ItemStack buildToggleItem(Material icon, String title, boolean enabled, String description) {
        String status = enabled ? "&aENABLED" : "&cDISABLED";
        return buildItem(
                icon,
                title,
                List.of(
                        "&7Status: " + status,
                        "&8",
                        "&7" + description,
                        "&eClick to toggle"
                )
        );
    }

    private ItemStack buildItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(color(name));
        if (!lore.isEmpty()) {
            meta.setLore(lore.stream().map(this::color).toList());
        }
        item.setItemMeta(meta);
        return item;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private String toPercent(double chance) {
        return String.format(Locale.ROOT, "%.0f%%", chance * 100.0D);
    }

    private static final class AdminGuiHolder implements InventoryHolder {
        private Inventory inventory;

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
