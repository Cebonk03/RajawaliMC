// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Pumpkin extends MaterialData implements Directional
{
    public Pumpkin() {
        super(Material.LEGACY_PUMPKIN);
    }
    
    public Pumpkin(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Pumpkin(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Pumpkin(final Material type, final byte data) {
        super(type, data);
    }
    
    public boolean isLit() {
        return this.getItemType() == Material.LEGACY_JACK_O_LANTERN;
    }
    
    @Override
    public void setFacingDirection(final BlockFace face) {
        byte data = 0;
        switch (face) {
            case NORTH: {
                data = 0;
                break;
            }
            case EAST: {
                data = 1;
                break;
            }
            case SOUTH: {
                data = 2;
                break;
            }
            default: {
                data = 3;
                break;
            }
        }
        this.setData(data);
    }
    
    @Override
    public BlockFace getFacing() {
        final byte data = this.getData();
        switch (data) {
            case 0: {
                return BlockFace.NORTH;
            }
            case 1: {
                return BlockFace.EAST;
            }
            case 2: {
                return BlockFace.SOUTH;
            }
            default: {
                return BlockFace.EAST;
            }
        }
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing()) + " " + (this.isLit() ? "" : "NOT ") + "LIT";
    }
    
    @Override
    public Pumpkin clone() {
        return (Pumpkin)super.clone();
    }
}
