// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Chest extends DirectionalContainer
{
    public Chest() {
        super(Material.LEGACY_CHEST);
    }
    
    public Chest(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public Chest(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Chest(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public Chest clone() {
        return (Chest)super.clone();
    }
}
