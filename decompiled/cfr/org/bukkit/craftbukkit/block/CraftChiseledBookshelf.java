/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.SelectableSlotContainer;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.phys.Vec2;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.ChiseledBookshelf;
import org.bukkit.block.data.Directional;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.inventory.CraftInventoryChiseledBookshelf;
import org.bukkit.inventory.ChiseledBookshelfInventory;
import org.bukkit.util.Vector;

public class CraftChiseledBookshelf
extends CraftBlockEntityState<ChiseledBookShelfBlockEntity>
implements ChiseledBookshelf {
    private static transient /* synthetic */ String powbjKYtPs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftChiseledBookshelf(World world, ChiseledBookShelfBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftChiseledBookshelf(CraftChiseledBookshelf state, Location location) {
        super(state, location);
    }

    @Override
    public int getLastInteractedSlot() {
        return ((ChiseledBookShelfBlockEntity)this.getSnapshot()).getLastInteractedSlot();
    }

    @Override
    public void setLastInteractedSlot(int lastInteractedSlot) {
        ((ChiseledBookShelfBlockEntity)this.getSnapshot()).lastInteractedSlot = lastInteractedSlot;
    }

    @Override
    public ChiseledBookshelfInventory getSnapshotInventory() {
        return new CraftInventoryChiseledBookshelf((ChiseledBookShelfBlockEntity)this.getSnapshot());
    }

    @Override
    public ChiseledBookshelfInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryChiseledBookshelf((ChiseledBookShelfBlockEntity)this.getBlockEntity());
    }

    @Override
    public int getSlot(Vector clickVector) {
        Vec2 faceVector;
        BlockFace facing = ((Directional)this.getBlockData()).getFacing();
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
        return CraftChiseledBookshelf.getHitSlot(faceVector);
    }

    private static int getHitSlot(Vec2 vec2) {
        int rows = 2;
        int columns = 3;
        int row = SelectableSlotContainer.getSection(1.0f - vec2.y, 2);
        int column = SelectableSlotContainer.getSection(vec2.x, 3);
        return column + row * 3;
    }

    @Override
    public CraftChiseledBookshelf copy() {
        return new CraftChiseledBookshelf(this, null);
    }

    @Override
    public CraftChiseledBookshelf copy(Location location) {
        return new CraftChiseledBookshelf(this, location);
    }
}

