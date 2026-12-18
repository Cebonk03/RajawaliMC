/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityDropItemEvent;

public class ItemUtils {
    private static transient /* synthetic */ String uuWEfGjfPj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static InteractionResult startUsingInstantly(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack, boolean preventDuplicates) {
        boolean hasInfiniteMaterials = player.hasInfiniteMaterials();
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

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack) {
        return ItemUtils.createFilledResult(emptyStack, player, filledStack, true);
    }

    public static void onContainerDestroyed(ItemEntity container, Iterable<ItemStack> contents) {
        Level level = container.level();
        if (!level.isClientSide()) {
            contents.forEach(itemStack -> {
                ItemEntity droppedItem = new ItemEntity(level, container.getX(), container.getY(), container.getZ(), (ItemStack)itemStack);
                EntityDropItemEvent event = new EntityDropItemEvent(container.getBukkitEntity(), (Item)((Object)droppedItem.getBukkitEntity()));
                if (event.callEvent()) {
                    level.addFreshEntity(droppedItem);
                }
            });
        }
    }
}

