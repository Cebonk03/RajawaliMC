// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.Location;
import org.bukkit.block.DoubleChest;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.MenuProvider;
import org.bukkit.inventory.DoubleChestInventory;

public class CraftInventoryDoubleChest extends CraftInventory implements DoubleChestInventory
{
    public MenuProvider provider;
    private final CraftInventory left;
    private final CraftInventory right;
    
    public CraftInventoryDoubleChest(final ChestBlock.DoubleInventory inventory) {
        super(inventory.container);
        this.provider = inventory;
        this.left = new CraftInventory(inventory.container.container1);
        this.right = new CraftInventory(inventory.container.container2);
    }
    
    public CraftInventoryDoubleChest(final CompoundContainer largeChest) {
        super(largeChest);
        if (largeChest.container1 instanceof CompoundContainer) {
            this.left = new CraftInventoryDoubleChest((CompoundContainer)largeChest.container1);
        }
        else {
            this.left = new CraftInventory(largeChest.container1);
        }
        if (largeChest.container2 instanceof CompoundContainer) {
            this.right = new CraftInventoryDoubleChest((CompoundContainer)largeChest.container2);
        }
        else {
            this.right = new CraftInventory(largeChest.container2);
        }
    }
    
    @Override
    public Inventory getLeftSide() {
        return this.left;
    }
    
    @Override
    public Inventory getRightSide() {
        return this.right;
    }
    
    @Override
    public void setContents(final ItemStack[] items) {
        Preconditions.checkArgument(items.length <= this.getInventory().getContainerSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getInventory().getContainerSize());
        final ItemStack[] leftItems = new ItemStack[this.left.getSize()];
        final ItemStack[] rightItems = new ItemStack[this.right.getSize()];
        System.arraycopy(items, 0, leftItems, 0, Math.min(this.left.getSize(), items.length));
        this.left.setContents(leftItems);
        if (items.length >= this.left.getSize()) {
            System.arraycopy(items, this.left.getSize(), rightItems, 0, Math.min(this.right.getSize(), items.length - this.left.getSize()));
            this.right.setContents(rightItems);
        }
    }
    
    @Override
    public DoubleChest getHolder() {
        return new DoubleChest(this);
    }
    
    @Override
    public DoubleChest getHolder(final boolean useSnapshot) {
        return this.getHolder();
    }
    
    @Override
    public Location getLocation() {
        return this.getLeftSide().getLocation().add(this.getRightSide().getLocation()).multiply(0.5);
    }
}
