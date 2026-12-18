// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUtils
{
    public static InteractionResult startUsingInstantly(final Level level, final Player player, final InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
    
    public static ItemStack createFilledResult(final ItemStack emptyStack, final Player player, final ItemStack filledStack, final boolean preventDuplicates) {
        final boolean hasInfiniteMaterials = player.hasInfiniteMaterials();
        if (preventDuplicates && hasInfiniteMaterials) {
            if (!player.getInventory().contains(filledStack)) {
                player.getInventory().add(filledStack);
            }
            return emptyStack;
        }
        emptyStack.consume(1, player);
        if (emptyStack.isEmpty()) {
            return filledStack;
        }
        if (!player.getInventory().add(filledStack)) {
            player.drop(filledStack, false);
        }
        return emptyStack;
    }
    
    public static ItemStack createFilledResult(final ItemStack emptyStack, final Player player, final ItemStack filledStack) {
        return createFilledResult(emptyStack, player, filledStack, true);
    }
    
    public static void onContainerDestroyed(final ItemEntity container, final Iterable<ItemStack> contents) {
        final Level level = container.level();
        if (!level.isClientSide()) {
            contents.forEach(itemStack -> {
                final ItemEntity droppedItem = new ItemEntity(level, container.getX(), container.getY(), container.getZ(), itemStack);
                final EntityDropItemEvent event = new EntityDropItemEvent(container.getBukkitEntity(), (Item)droppedItem.getBukkitEntity());
                if (event.callEvent()) {
                    level.addFreshEntity(droppedItem);
                }
            });
        }
    }
}
