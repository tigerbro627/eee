package dev.inventorystealer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Death hook. ALLOW_DEATH runs BEFORE vanilla death handling (and before the keepInventory
 * gamerule is checked), so we empty the victim's inventory onto the ground right there.
 * Vanilla then finds nothing left to keep, which makes this work with keepInventory on or off.
 */
public final class StealerEvents {
    /** Also wipe the victim's XP so they are left with nothing. Set to false to keep XP. */
    private static final boolean CLEAR_XP = true;

    private StealerEvents() {}

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer victim)) return true;
            if (!(source.getEntity() instanceof ServerPlayer killer)) return true;
            if (killer == victim) return true;

            ItemStack weapon = weaponOf(source, killer);
            if (!StealerItem.has(weapon)) return true;

            // Drop everything (hotbar, main inventory, armor, offhand) at the victim's feet.
            victim.getInventory().dropAll();
            if (CLEAR_XP) {
                victim.setExperienceLevels(0);
                victim.setExperiencePoints(0);
            }

            // The tool destroys itself.
            destroyOne(killer);
            killer.sendSystemMessage(Component.literal("Your Inventory Stealer shattered!")
                    .withStyle(ChatFormatting.DARK_RED), true);
            return true; // let the player die normally
        });
    }

    /** The item used for the kill (melee item, or the bow/crossbow/trident that fired a projectile). */
    private static ItemStack weaponOf(DamageSource source, ServerPlayer killer) {
        ItemStack weapon = source.getWeaponItem();
        if (weapon != null && !weapon.isEmpty()) return weapon;
        if (source.getDirectEntity() == killer) return killer.getMainHandItem();
        return ItemStack.EMPTY;
    }

    /** Removes one Inventory Stealer item from the killer (hands first, then the rest of the inventory). */
    private static void destroyOne(ServerPlayer killer) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (StealerItem.has(killer.getItemInHand(hand))) {
                killer.setItemInHand(hand, ItemStack.EMPTY);
                return;
            }
        }
        Inventory inv = killer.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (StealerItem.has(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
                return;
            }
        }
    }
}
