// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Dispenser extends FurnaceAndDispenser
{
    public Dispenser() {
        super(Material.LEGACY_DISPENSER);
    }
    
    public Dispenser(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Dispenser(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Dispenser(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = 0;
        switch (face) {
            case DOWN: {
                data = 0;
                break;
            }
            case UP: {
                data = 1;
                break;
            }
            case NORTH: {
                data = 2;
                break;
            }
            case SOUTH: {
                data = 3;
                break;
            }
            case WEST: {
                data = 4;
                break;
            }
            default: {
                data = 5;
                break;
            }
        }
        this.setData(data);
    }
    
    @Override
    public BlockFace getFacing() {
        final int data = this.getData() & 0x7;
        switch (data) {
            case 0: {
                return BlockFace.DOWN;
            }
            case 1: {
                return BlockFace.UP;
            }
            case 2: {
                return BlockFace.NORTH;
            }
            case 3: {
                return BlockFace.SOUTH;
            }
            case 4: {
                return BlockFace.WEST;
            }
            default: {
                return BlockFace.EAST;
            }
        }
    }
    
    @Override
    public Dispenser clone() {
        return (Dispenser)super.clone();
    }
}
