// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.storage.ValueInput;
import purpur.PurpurConfig;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.SimpleContainer;

public class PlayerEnderChestContainer extends SimpleContainer
{
    private EnderChestBlockEntity activeChest;
    private final Player owner;
    
    @Override
    public InventoryHolder getOwner() {
        return this.owner.getBukkitEntity();
    }
    
    @Override
    public Location getLocation() {
        return (this.activeChest != null) ? CraftLocation.toBukkit(this.activeChest.getBlockPos(), this.activeChest.getLevel()) : null;
    }
    
    public PlayerEnderChestContainer(final Player owner) {
        super(PurpurConfig.enderChestSixRows ? 54 : 27);
        this.owner = owner;
    }
    
    @Override
    public int getContainerSize() {
        return (this.owner.sixRowEnderchestSlotCount < 0) ? super.getContainerSize() : this.owner.sixRowEnderchestSlotCount;
    }
    
    public void setActiveChest(final EnderChestBlockEntity enderChestBlockEntity) {
        this.activeChest = enderChestBlockEntity;
    }
    
    public boolean isActiveChest(final EnderChestBlockEntity enderChest) {
        return this.activeChest == enderChest;
    }
    
    public void fromSlots(final ValueInput.TypedInputList<ItemStackWithSlot> input) {
        for (int i = 0; i < this.getContainerSize(); ++i) {
            this.setItem(i, ItemStack.EMPTY);
        }
        for (final ItemStackWithSlot itemStackWithSlot : input) {
            if (itemStackWithSlot.isValidInContainer(this.getContainerSize())) {
                this.setItem(itemStackWithSlot.slot(), itemStackWithSlot.stack());
            }
        }
    }
    
    public void storeAsSlots(final ValueOutput.TypedOutputList<ItemStackWithSlot> output) {
        for (int i = 0; i < this.getContainerSize(); ++i) {
            final ItemStack item = this.getItem(i);
            if (!item.isEmpty()) {
                output.add(new ItemStackWithSlot(i, item));
            }
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return (this.activeChest == null || this.activeChest.stillValid(player)) && super.stillValid(player);
    }
    
    @Override
    public void startOpen(final ContainerUser user) {
        if (this.activeChest != null) {
            this.activeChest.startOpen(user);
        }
        super.startOpen(user);
    }
    
    @Override
    public void stopOpen(final ContainerUser user) {
        if (this.activeChest != null) {
            this.activeChest.stopOpen(user);
        }
        super.stopOpen(user);
        this.activeChest = null;
    }
}
