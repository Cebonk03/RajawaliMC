// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
import org.bukkit.block.BlockFace;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Hanging;

public class CraftHanging extends CraftBlockAttachedEntity implements Hanging
{
    public CraftHanging(final CraftServer server, final HangingEntity entity) {
        super(server, entity);
    }
    
    @Override
    public BlockFace getAttachedFace() {
        return this.getFacing().getOppositeFace();
    }
    
    public void setFacingDirection(final BlockFace face) {
        this.setFacingDirection(face, false);
    }
    
    @Override
    public boolean setFacingDirection(final BlockFace face, final boolean force) {
        final HangingEntity hanging = this.getHandle();
        final Direction dir = hanging.getDirection();
        switch (face) {
            case SOUTH: {
                this.getHandle().setDirection(Direction.SOUTH);
                break;
            }
            case WEST: {
                this.getHandle().setDirection(Direction.WEST);
                break;
            }
            case NORTH: {
                this.getHandle().setDirection(Direction.NORTH);
                break;
            }
            case EAST: {
                this.getHandle().setDirection(Direction.EAST);
                break;
            }
            default: {
                throw new IllegalArgumentException(String.format("%s is not a valid facing direction", face));
            }
        }
        if (!force && !this.getHandle().generation && !hanging.survives()) {
            hanging.setDirection(dir);
            return false;
        }
        return true;
    }
    
    @Override
    public BlockFace getFacing() {
        final Direction direction = this.getHandle().getDirection();
        if (direction == null) {
            return BlockFace.SELF;
        }
        return CraftBlock.notchToBlockFace(direction);
    }
    
    @Override
    public HangingEntity getHandle() {
        return (HangingEntity)super.entity;
    }
}
