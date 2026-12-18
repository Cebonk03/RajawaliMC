// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.Level;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftInventoryLectern;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Lectern;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

public class CraftLectern extends CraftBlockEntityState<LecternBlockEntity> implements Lectern
{
    public CraftLectern(final World world, final LecternBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftLectern(final CraftLectern state, final Location location) {
        super(state, location);
    }
    
    @Override
    public int getPage() {
        return this.getSnapshot().getPage();
    }
    
    @Override
    public void setPage(final int page) {
        this.getSnapshot().setPage(page);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventoryLectern(this.getSnapshot().bookAccess);
    }
    
    @Override
    public Inventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryLectern(this.getBlockEntity().bookAccess);
    }
    
    @Override
    public boolean update(final boolean force, final boolean applyPhysics) {
        final boolean result = super.update(force, applyPhysics);
        if (result && this.getType() == Material.LECTERN && this.getWorldHandle() instanceof Level) {
            LecternBlock.signalPageChange(super.world.getHandle(), this.getPosition(), this.getHandle());
        }
        return result;
    }
    
    @Override
    public CraftLectern copy() {
        return new CraftLectern(this, null);
    }
    
    @Override
    public CraftLectern copy(final Location location) {
        return new CraftLectern(this, location);
    }
}
