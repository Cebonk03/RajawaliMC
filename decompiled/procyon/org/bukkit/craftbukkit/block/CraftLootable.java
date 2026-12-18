// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.RandomizableContainer;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Location;
import org.bukkit.World;
import com.destroystokyo.paper.loottable.PaperLootableBlockInventory;
import org.bukkit.loot.Lootable;
import org.bukkit.Nameable;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

public abstract class CraftLootable<T extends RandomizableContainerBlockEntity> extends CraftContainer<T> implements Nameable, Lootable, PaperLootableBlockInventory
{
    public CraftLootable(final World world, final T blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftLootable(final CraftLootable<T> state, final Location location) {
        super(state, location);
    }
    
    @Override
    public void applyTo(final T blockEntity) {
        super.applyTo(blockEntity);
        if (this.getSnapshot().lootTable == null) {
            blockEntity.setLootTable(null, 0L);
        }
    }
    
    @Override
    public Level getNMSWorld() {
        return ((CraftWorld)this.getWorld()).getHandle();
    }
    
    @Override
    public RandomizableContainer getRandomizableContainer() {
        return this.getSnapshot();
    }
    
    @Override
    public abstract CraftLootable<T> copy();
    
    @Override
    public abstract CraftLootable<T> copy(final Location p0);
}
