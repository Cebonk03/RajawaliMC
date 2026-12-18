// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Skull extends MaterialData implements Directional
{
    public Skull() {
        super(Material.LEGACY_SKULL);
    }
    
    public Skull(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Skull(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Skull(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        int data = 0;
        switch (face) {
            default: {
                data = 1;
                break;
            }
            case NORTH: {
                data = 2;
                break;
            }
            case WEST: {
                data = 4;
                break;
            }
            case SOUTH: {
                data = 3;
                break;
            }
            case EAST: {
                data = 5;
                break;
            }
        }
        this.setData((byte)data);
    }
    
    @Override
    public BlockFace getFacing() {
        final int data = this.getData();
        switch (data) {
            default: {
                return BlockFace.SELF;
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
            case 5: {
                return BlockFace.EAST;
            }
        }
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing());
    }
    
    @Override
    public Skull clone() {
        return (Skull)super.clone();
    }
}
