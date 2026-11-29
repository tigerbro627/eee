package dev.inventorystealer;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** Helper for the real "Inventory Stealer" enchantment (data/inventorystealer/enchantment/inventory_stealer.json). */
public final class StealerItem {
    public static final String ENCHANT_ID = "inventorystealer:inventory_stealer";

    private StealerItem() {}

    /** True if the item carries the Inventory Stealer enchantment (books store theirs separately, so they never count). */
    public static boolean has(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        for (Holder<Enchantment> e : stack.getEnchantments().keySet()) {
            if (ENCHANT_ID.equals(e.getRegisteredName())) return true;
        }
        return false;
    }
}
