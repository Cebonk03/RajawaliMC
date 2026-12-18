// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;

public enum BlockFace
{
    NORTH(0, 0, -1), 
    EAST(1, 0, 0), 
    SOUTH(0, 0, 1), 
    WEST(-1, 0, 0), 
    UP(0, 1, 0), 
    DOWN(0, -1, 0), 
    NORTH_EAST(BlockFace.NORTH, BlockFace.EAST), 
    NORTH_WEST(BlockFace.NORTH, BlockFace.WEST), 
    SOUTH_EAST(BlockFace.SOUTH, BlockFace.EAST), 
    SOUTH_WEST(BlockFace.SOUTH, BlockFace.WEST), 
    WEST_NORTH_WEST(BlockFace.WEST, BlockFace.NORTH_WEST), 
    NORTH_NORTH_WEST(BlockFace.NORTH, BlockFace.NORTH_WEST), 
    NORTH_NORTH_EAST(BlockFace.NORTH, BlockFace.NORTH_EAST), 
    EAST_NORTH_EAST(BlockFace.EAST, BlockFace.NORTH_EAST), 
    EAST_SOUTH_EAST(BlockFace.EAST, BlockFace.SOUTH_EAST), 
    SOUTH_SOUTH_EAST(BlockFace.SOUTH, BlockFace.SOUTH_EAST), 
    SOUTH_SOUTH_WEST(BlockFace.SOUTH, BlockFace.SOUTH_WEST), 
    WEST_SOUTH_WEST(BlockFace.WEST, BlockFace.SOUTH_WEST), 
    SELF(0, 0, 0);
    
    private final int modX;
    private final int modY;
    private final int modZ;
    
    private BlockFace(final int modX, final int modY, final int modZ) {
        this.modX = modX;
        this.modY = modY;
        this.modZ = modZ;
    }
    
    private BlockFace(final BlockFace face1, final BlockFace face2) {
        this.modX = face1.getModX() + face2.getModX();
        this.modY = face1.getModY() + face2.getModY();
        this.modZ = face1.getModZ() + face2.getModZ();
    }
    
    public int getModX() {
        return this.modX;
    }
    
    public int getModY() {
        return this.modY;
    }
    
    public int getModZ() {
        return this.modZ;
    }
    
    @NotNull
    public Vector getDirection() {
        final Vector direction = new Vector(this.modX, this.modY, this.modZ);
        if (this.modX != 0 || this.modY != 0 || this.modZ != 0) {
            direction.normalize();
        }
        return direction;
    }
    
    public boolean isCartesian() {
        switch (this.ordinal()) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5: {
                return true;
            }
            default: {
                return false;
            }
        }
    }
    
    @NotNull
    public BlockFace getOppositeFace() {
        switch (this.ordinal()) {
            case 0: {
                return BlockFace.SOUTH;
            }
            case 2: {
                return BlockFace.NORTH;
            }
            case 1: {
                return BlockFace.WEST;
            }
            case 3: {
                return BlockFace.EAST;
            }
            case 4: {
                return BlockFace.DOWN;
            }
            case 5: {
                return BlockFace.UP;
            }
            case 6: {
                return BlockFace.SOUTH_WEST;
            }
            case 7: {
                return BlockFace.SOUTH_EAST;
            }
            case 8: {
                return BlockFace.NORTH_WEST;
            }
            case 9: {
                return BlockFace.NORTH_EAST;
            }
            case 10: {
                return BlockFace.EAST_SOUTH_EAST;
            }
            case 11: {
                return BlockFace.SOUTH_SOUTH_EAST;
            }
            case 12: {
                return BlockFace.SOUTH_SOUTH_WEST;
            }
            case 13: {
                return BlockFace.WEST_SOUTH_WEST;
            }
            case 14: {
                return BlockFace.WEST_NORTH_WEST;
            }
            case 15: {
                return BlockFace.NORTH_NORTH_WEST;
            }
            case 16: {
                return BlockFace.NORTH_NORTH_EAST;
            }
            case 17: {
                return BlockFace.EAST_NORTH_EAST;
            }
            case 18: {
                return BlockFace.SELF;
            }
            default: {
                return BlockFace.SELF;
            }
        }
    }
}
