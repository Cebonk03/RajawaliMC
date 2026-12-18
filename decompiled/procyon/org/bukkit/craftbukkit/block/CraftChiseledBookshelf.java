// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.SelectableSlotContainer;
import org.bukkit.block.BlockFace;
import net.minecraft.world.phys.Vec2;
import org.bukkit.block.data.Directional;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.inventory.CraftInventoryChiseledBookshelf;
import org.bukkit.inventory.ChiseledBookshelfInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.ChiseledBookshelf;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;

public class CraftChiseledBookshelf extends CraftBlockEntityState<ChiseledBookShelfBlockEntity> implements ChiseledBookshelf
{
    public CraftChiseledBookshelf(final World world, final ChiseledBookShelfBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftChiseledBookshelf(final CraftChiseledBookshelf state, final Location location) {
        super(state, location);
    }
    
    @Override
    public int getLastInteractedSlot() {
        return this.getSnapshot().getLastInteractedSlot();
    }
    
    @Override
    public void setLastInteractedSlot(final int lastInteractedSlot) {
        this.getSnapshot().lastInteractedSlot = lastInteractedSlot;
    }
    
    @Override
    public ChiseledBookshelfInventory getSnapshotInventory() {
        return new CraftInventoryChiseledBookshelf(this.getSnapshot());
    }
    
    @Override
    public ChiseledBookshelfInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryChiseledBookshelf(this.getBlockEntity());
    }
    
    @Override
    public int getSlot(final Vector clickVector) {
        final BlockFace facing = ((Directional)this.getBlockData()).getFacing();
        Vec2 faceVector = null;
        switch (facing) {
            case NORTH: {
                faceVector = new Vec2((float)(1.0 - clickVector.getX()), (float)clickVector.getY());
                break;
            }
            case SOUTH: {
                faceVector = new Vec2((float)clickVector.getX(), (float)clickVector.getY());
                break;
            }
            case WEST: {
                faceVector = new Vec2((float)clickVector.getZ(), (float)clickVector.getY());
                break;
            }
            case EAST: {
                faceVector = new Vec2((float)(1.0 - clickVector.getZ()), (float)clickVector.getY());
                break;
            }
            default: {
                return -1;
            }
        }
        return getHitSlot(faceVector);
    }
    
    private static int getHitSlot(final Vec2 vec2) {
        final int rows = 2;
        final int columns = 3;
        final int row = SelectableSlotContainer.getSection(1.0f - vec2.y, 2);
        final int column = SelectableSlotContainer.getSection(vec2.x, 3);
        return column + row * 3;
    }
    
    @Override
    public CraftChiseledBookshelf copy() {
        return new CraftChiseledBookshelf(this, null);
    }
    
    @Override
    public CraftChiseledBookshelf copy(final Location location) {
        return new CraftChiseledBookshelf(this, location);
    }
}
