package com.arcstone.core.enchant;

import com.arcstone.core.config.RuleSettings;
import java.util.ArrayList;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class EnchantPolicySanitizer {
    private final Enchantment protectionEnchant;
    private final Enchantment sharpnessEnchant;
    private final Enchantment fireAspectEnchant;

    public EnchantPolicySanitizer() {
        this.protectionEnchant = requireEnchantment("protection");
        this.sharpnessEnchant = requireEnchantment("sharpness");
        this.fireAspectEnchant = requireEnchantment("fire_aspect");
    }

    public Enchantment getProtectionEnchant() {
        return protectionEnchant;
    }

    public Enchantment getFireAspectEnchant() {
        return fireAspectEnchant;
    }

    public Enchantment getSharpnessEnchant() {
        return sharpnessEnchant;
    }

    public ItemStack sanitize(ItemStack input, RuleSettings settings) {
        if (input == null || input.getType() == Material.AIR) {
            return input;
        }

        ItemStack output = input.clone();
        ItemMeta meta = output.getItemMeta();
        if (meta == null) {
            return input;
        }

        boolean changed = false;

        if (settings.isMaceEnchantDisabled() && isMace(output.getType())) {
            if (!meta.getEnchants().isEmpty()) {
                for (Enchantment enchantment : new ArrayList<>(meta.getEnchants().keySet())) {
                    meta.removeEnchant(enchantment);
                }
                changed = true;
            }
        }

        if (settings.isFireAspectDisabled() && meta.hasEnchant(fireAspectEnchant)) {
            meta.removeEnchant(fireAspectEnchant);
            changed = true;
        }

        if (settings.isProtectionCapEnabled()) {
            int level = meta.getEnchantLevel(protectionEnchant);
            if (level > settings.getProtectionMaxLevel()) {
                meta.removeEnchant(protectionEnchant);
                meta.addEnchant(protectionEnchant, settings.getProtectionMaxLevel(), true);
                changed = true;
            }
        }

        if (settings.isSharpnessCapEnabled()) {
            int level = meta.getEnchantLevel(sharpnessEnchant);
            if (level > settings.getSharpnessMaxLevel()) {
                meta.removeEnchant(sharpnessEnchant);
                meta.addEnchant(sharpnessEnchant, settings.getSharpnessMaxLevel(), true);
                changed = true;
            }
        }

        if (meta instanceof EnchantmentStorageMeta storageMeta) {
            if (settings.isMaceEnchantDisabled() && isMace(output.getType()) && !storageMeta.getStoredEnchants().isEmpty()) {
                for (Enchantment enchantment : new ArrayList<>(storageMeta.getStoredEnchants().keySet())) {
                    storageMeta.removeStoredEnchant(enchantment);
                }
                changed = true;
            }

            if (settings.isFireAspectDisabled() && storageMeta.hasStoredEnchant(fireAspectEnchant)) {
                storageMeta.removeStoredEnchant(fireAspectEnchant);
                changed = true;
            }

            if (settings.isProtectionCapEnabled()) {
                int storedLevel = storageMeta.getStoredEnchantLevel(protectionEnchant);
                if (storedLevel > settings.getProtectionMaxLevel()) {
                    storageMeta.removeStoredEnchant(protectionEnchant);
                    storageMeta.addStoredEnchant(protectionEnchant, settings.getProtectionMaxLevel(), true);
                    changed = true;
                }
            }

            if (settings.isSharpnessCapEnabled()) {
                int storedLevel = storageMeta.getStoredEnchantLevel(sharpnessEnchant);
                if (storedLevel > settings.getSharpnessMaxLevel()) {
                    storageMeta.removeStoredEnchant(sharpnessEnchant);
                    storageMeta.addStoredEnchant(sharpnessEnchant, settings.getSharpnessMaxLevel(), true);
                    changed = true;
                }
            }
        }

        if (!changed) {
            return input;
        }

        output.setItemMeta(meta);
        return output;
    }

    private Enchantment requireEnchantment(String key) {
        Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(key));
        if (enchantment == null) {
            throw new IllegalStateException("Missing enchantment key: " + key);
        }
        return enchantment;
    }

    private boolean isMace(Material material) {
        return material != null && "MACE".equals(material.name());
    }
}
