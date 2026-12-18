/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import com.destroystokyo.paper.loottable.PaperLootableBlockInventory;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.bukkit.Location;
import org.bukkit.Nameable;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftContainer;
import org.bukkit.loot.Lootable;

public abstract class CraftLootable<T extends RandomizableContainerBlockEntity>
extends CraftContainer<T>
implements Nameable,
Lootable,
PaperLootableBlockInventory {
    public CraftLootable(World world, T blockEntity) {
        super(world, blockEntity);
    }

    protected CraftLootable(CraftLootable<T> state, Location location) {
        super(state, location);
    }

    @Override
    public void applyTo(T blockEntity) {
        super.applyTo(blockEntity);
        if (((RandomizableContainerBlockEntity)this.getSnapshot()).lootTable == null) {
            blockEntity.setLootTable(null, 0L);
        }
    }

    @Override
    public Level getNMSWorld() {
        return ((CraftWorld)this.getWorld()).getHandle();
    }

    @Override
    public RandomizableContainer getRandomizableContainer() {
        return (RandomizableContainer)this.getSnapshot();
    }

    @Override
    public abstract CraftLootable<T> copy();

    @Override
    public abstract CraftLootable<T> copy(Location var1);
}

