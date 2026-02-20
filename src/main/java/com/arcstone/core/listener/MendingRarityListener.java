package com.arcstone.core.listener;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.RuleSettings;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class MendingRarityListener implements Listener {
    private final ArcstoneCorePlugin plugin;
    private final Enchantment mendingEnchant;

    public MendingRarityListener(ArcstoneCorePlugin plugin) {
        this.plugin = plugin;
        this.mendingEnchant = requireEnchantment("mending");
    }

    @EventHandler(ignoreCancelled = true)
    public void onVillagerAcquireTrade(VillagerAcquireTradeEvent event) {
        RuleSettings settings = plugin.getRuleSettings();
        if (!settings.isVillagerMendingRarityEnabled()) {
            return;
        }

        MerchantRecipe recipe = event.getRecipe();
        if (recipe == null) {
            return;
        }

        if (!hasMending(recipe.getResult())) {
            return;
        }

        if (rollSuccess(settings.getVillagerMendingKeepChance())) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        RuleSettings settings = plugin.getRuleSettings();
        if (!settings.isFishingMendingRarityEnabled()) {
            return;
        }

        if (!(event.getCaught() instanceof Item caughtEntity)) {
            return;
        }

        ItemStack caughtItem = caughtEntity.getItemStack();
        if (!hasMending(caughtItem)) {
            return;
        }

        if (rollSuccess(settings.getFishingMendingKeepChance())) {
            return;
        }

        caughtEntity.setItemStack(new ItemStack(Material.COD, Math.max(1, caughtItem.getAmount())));
    }

    private boolean rollSuccess(double keepChance) {
        return ThreadLocalRandom.current().nextDouble() <= keepChance;
    }

    private boolean hasMending(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        if (meta.hasEnchant(mendingEnchant)) {
            return true;
        }

        if (meta instanceof EnchantmentStorageMeta storageMeta) {
            return storageMeta.hasStoredEnchant(mendingEnchant);
        }

        return false;
    }

    private Enchantment requireEnchantment(String key) {
        Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(key));
        if (enchantment == null) {
            throw new IllegalStateException("Missing enchantment key: " + key);
        }
        return enchantment;
    }
}
