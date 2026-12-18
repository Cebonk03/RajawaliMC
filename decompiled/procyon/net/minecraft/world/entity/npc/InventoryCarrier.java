// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;

public interface InventoryCarrier
{
    public static final String TAG_INVENTORY = "Inventory";
    
    SimpleContainer getInventory();
    
    default void pickUpItem(final ServerLevel level, final Mob mob, final InventoryCarrier carrier, final ItemEntity itemEntity) {
        final ItemStack item = itemEntity.getItem();
        if (mob.wantsToPickUp(level, item)) {
            final SimpleContainer inventory = carrier.getInventory();
            final boolean canAddItem = inventory.canAddItem(item);
            if (!canAddItem) {
                return;
            }
            final ItemStack remaining = new SimpleContainer(inventory).addItem(item);
            if (CraftEventFactory.callEntityPickupItemEvent(mob, itemEntity, remaining.getCount()).isCancelled()) {
                return;
            }
            mob.onItemPickup(itemEntity);
            final int count = item.getCount();
            final ItemStack itemStack = inventory.addItem(item);
            mob.take(itemEntity, count - itemStack.getCount());
            if (itemStack.isEmpty()) {
                itemEntity.discard(EntityRemoveEvent.Cause.PICKUP);
            }
            else {
                item.setCount(itemStack.getCount());
            }
        }
    }
    
    default void readInventoryFromTag(final ValueInput input) {
        input.list("Inventory", ItemStack.CODEC).ifPresent(typedInputList -> this.getInventory().fromItemList(typedInputList));
    }
    
    default void writeInventoryToTag(final ValueOutput output) {
        this.getInventory().storeAsItemList(output.list("Inventory", ItemStack.CODEC));
    }
}
