// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Torch extends SimpleAttachableMaterialData
{
    public Torch() {
        super(Material.LEGACY_TORCH);
    }
    
    public Torch(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Torch(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public BlockFace getAttachedFace() {
        final byte data = this.getData();
        switch (data) {
            case 1: {
                return BlockFace.WEST;
            }
            case 2: {
                return BlockFace.EAST;
            }
            case 3: {
                return BlockFace.NORTH;
            }
            case 4: {
                return BlockFace.SOUTH;
            }
            default: {
                return BlockFace.DOWN;
            }
        }
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = 0;
        switch (face) {
            case EAST: {
                data = 1;
                break;
            }
            case WEST: {
                data = 2;
                break;
            }
            case SOUTH: {
                data = 3;
                break;
            }
            case NORTH: {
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
    public Torch clone() {
        return (Torch)super.clone();
    }
}
