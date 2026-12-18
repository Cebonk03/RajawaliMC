// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource;
import org.bukkit.Material;
import org.bukkit.projectiles.BlockProjectileSource;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Dispenser;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;

public class CraftDispenser extends CraftLootable<DispenserBlockEntity> implements Dispenser
{
    public CraftDispenser(final World world, final DispenserBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftDispenser(final CraftDispenser state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public Inventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public BlockProjectileSource getBlockProjectileSource() {
        final Block block = this.getBlock();
        if (block.getType() != Material.DISPENSER) {
            return null;
        }
        return new CraftBlockProjectileSource((DispenserBlockEntity)this.getBlockEntityFromWorld());
    }
    
    @Override
    public boolean dispense() {
        this.ensureNoWorldGeneration();
        final Block block = this.getBlock();
        if (block.getType() == Material.DISPENSER) {
            final CraftWorld world = (CraftWorld)this.getWorld();
            final DispenserBlock dispense = (DispenserBlock)Blocks.DISPENSER;
            dispense.dispenseFrom(world.getHandle(), this.getHandle(), this.getPosition());
            return true;
        }
        return false;
    }
    
    @Override
    public CraftDispenser copy() {
        return new CraftDispenser(this, null);
    }
    
    @Override
    public CraftDispenser copy(final Location location) {
        return new CraftDispenser(this, location);
    }
}
