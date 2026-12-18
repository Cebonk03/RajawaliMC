// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Furnace extends FurnaceAndDispenser
{
    public Furnace() {
        super(Material.LEGACY_FURNACE);
    }
    
    public Furnace(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Furnace(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Furnace(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public Furnace clone() {
        return (Furnace)super.clone();
    }
}
