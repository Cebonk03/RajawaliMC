// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Stairs extends MaterialData implements Directional
{
    public Stairs(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Stairs(final Material type, final byte data) {
        super(type, data);
    }
    
    public BlockFace getAscendingDirection() {
        final byte data = this.getData();
        switch (data & 0x3) {
            default: {
                return BlockFace.EAST;
            }
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.SOUTH;
            }
            case 3: {
                return BlockFace.NORTH;
            }
        }
    }
    
    public BlockFace getDescendingDirection() {
        return this.getAscendingDirection().getOppositeFace();
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = 0;
        switch (face) {
            case NORTH: {
                data = 3;
                break;
            }
            case SOUTH: {
                data = 2;
                break;
            }
            default: {
                data = 0;
                break;
            }
            case WEST: {
                data = 1;
                break;
            }
        }
        this.setData((byte)((this.getData() & 0xC) | data));
    }
    
    @Override
    public BlockFace getFacing() {
        return this.getDescendingDirection();
    }
    
    public boolean isInverted() {
        return (this.getData() & 0x4) != 0x0;
    }
    
    public void setInverted(final boolean inv) {
        int dat = this.getData() & 0x3;
        if (inv) {
            dat |= 0x4;
        }
        this.setData((byte)dat);
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing()) + (this.isInverted() ? " inverted" : "");
    }
    
    @Override
    public Stairs clone() {
        return (Stairs)super.clone();
    }
}
