// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Observer extends MaterialData implements Directional, Redstone
{
    public Observer() {
        super(Material.LEGACY_OBSERVER);
    }
    
    public Observer(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Observer(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.11.2")
    public Observer(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPowered() {
        return (this.getData() & 0x8) == 0x8;
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = (byte)(this.getData() & 0x8);
        switch (face) {
            case DOWN: {
                data |= 0x0;
                break;
            }
            case UP: {
                data |= 0x1;
                break;
            }
            case SOUTH: {
                data |= 0x2;
                break;
            }
            case NORTH: {
                data |= 0x3;
                break;
            }
            case EAST: {
                data |= 0x4;
                break;
            }
            case WEST: {
                data |= 0x5;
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
                return BlockFace.SOUTH;
            }
            case 3: {
                return BlockFace.NORTH;
            }
            case 4: {
                return BlockFace.EAST;
            }
            case 5: {
                return BlockFace.WEST;
            }
            default: {
                throw new IllegalArgumentException("Illegal facing direction " + data);
            }
        }
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing());
    }
    
    @Override
    public Observer clone() {
        return (Observer)super.clone();
    }
}
