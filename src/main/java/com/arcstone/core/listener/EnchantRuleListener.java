package com.arcstone.core.listener;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.RuleSettings;
import com.arcstone.core.enchant.EnchantPolicySanitizer;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;

public final class EnchantRuleListener implements Listener {
    private final ArcstoneCorePlugin plugin;
    private final EnchantPolicySanitizer sanitizer;
    private final Enchantment protectionEnchant;
    private final Enchantment sharpnessEnchant;
    private final Enchantment fireAspectEnchant;

    public EnchantRuleListener(ArcstoneCorePlugin plugin, EnchantPolicySanitizer sanitizer) {
        this.plugin = plugin;
        this.sanitizer = sanitizer;
        this.protectionEnchant = sanitizer.getProtectionEnchant();
        this.sharpnessEnchant = sanitizer.getSharpnessEnchant();
        this.fireAspectEnchant = sanitizer.getFireAspectEnchant();
    }

    @EventHandler
    public void onPrepareEnchant(PrepareItemEnchantEvent event) {
        RuleSettings settings = plugin.getRuleSettings();
        ItemStack item = event.getItem();
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        if (settings.isMaceEnchantDisabled() && isMace(item.getType())) {
            event.setCancelled(true);
            return;
        }

        EnchantmentOffer[] offers = event.getOffers();
        if (offers == null) {
            return;
        }

        for (int i = 0; i < offers.length; i++) {
            EnchantmentOffer offer = offers[i];
            if (offer == null) {
                continue;
            }

            if (settings.isFireAspectDisabled() && fireAspectEnchant.equals(offer.getEnchantment())) {
                offers[i] = null;
                continue;
            }

            if (settings.isProtectionCapEnabled()
                    && protectionEnchant.equals(offer.getEnchantment())
                    && offer.getEnchantmentLevel() > settings.getProtectionMaxLevel()) {
                offer.setEnchantmentLevel(settings.getProtectionMaxLevel());
            }

            if (settings.isSharpnessCapEnabled()
                    && sharpnessEnchant.equals(offer.getEnchantment())
                    && offer.getEnchantmentLevel() > settings.getSharpnessMaxLevel()) {
                offer.setEnchantmentLevel(settings.getSharpnessMaxLevel());
            }
        }
    }

    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        RuleSettings settings = plugin.getRuleSettings();
        ItemStack target = event.getItem();
        if (target == null || target.getType() == Material.AIR) {
            return;
        }

        if (settings.isMaceEnchantDisabled() && isMace(target.getType())) {
            event.setCancelled(true);
            return;
        }

        Map<Enchantment, Integer> enchantsToAdd = event.getEnchantsToAdd();
        if (settings.isFireAspectDisabled()) {
            enchantsToAdd.remove(fireAspectEnchant);
        }

        if (settings.isProtectionCapEnabled()) {
            Integer level = enchantsToAdd.get(protectionEnchant);
            if (level != null && level > settings.getProtectionMaxLevel()) {
                enchantsToAdd.put(protectionEnchant, settings.getProtectionMaxLevel());
            }
        }

        if (settings.isSharpnessCapEnabled()) {
            Integer level = enchantsToAdd.get(sharpnessEnchant);
            if (level != null && level > settings.getSharpnessMaxLevel()) {
                enchantsToAdd.put(sharpnessEnchant, settings.getSharpnessMaxLevel());
            }
        }

        if (enchantsToAdd.isEmpty()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        RuleSettings settings = plugin.getRuleSettings();
        ItemStack result = event.getResult();
        if (result == null || result.getType() == Material.AIR) {
            return;
        }

        ItemStack sanitized = sanitizeResult(result, settings);

        if (settings.isMaceEnchantDisabled()
                && isMace(sanitized.getType())
                && hasNewEnchantments(event.getInventory(), sanitized)) {
            event.setResult(null);
            return;
        }

        event.setResult(sanitized);
    }

    private ItemStack sanitizeResult(ItemStack input, RuleSettings settings) {
        return sanitizer.sanitize(input, settings);
    }

    private boolean hasNewEnchantments(AnvilInventory inventory, ItemStack result) {
        ItemStack base = inventory.getItem(0);
        Map<Enchantment, Integer> baseEnchants = base == null ? Map.of() : base.getEnchantments();
        Map<Enchantment, Integer> resultEnchants = result.getEnchantments();

        for (Map.Entry<Enchantment, Integer> entry : resultEnchants.entrySet()) {
            int oldLevel = baseEnchants.getOrDefault(entry.getKey(), 0);
            if (entry.getValue() > oldLevel) {
                return true;
            }
        }
        return false;
    }

    private boolean isMace(Material material) {
        return material != null && "MACE".equals(material.name());
    }
}
