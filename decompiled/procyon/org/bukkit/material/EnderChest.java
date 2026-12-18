// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class EnderChest extends DirectionalContainer
{
    public EnderChest() {
        super(Material.LEGACY_ENDER_CHEST);
    }
    
    public EnderChest(final BlockFace direction) {
        this();
        this.setFacingDirection(direction);
    }
    
    public EnderChest(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public EnderChest(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public EnderChest clone() {
        return (EnderChest)super.clone();
    }
}
