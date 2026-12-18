// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class PoweredRail extends ExtendedRails implements Redstone
{
    public PoweredRail() {
        super(Material.LEGACY_POWERED_RAIL);
    }
    
    public PoweredRail(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public PoweredRail(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPowered() {
        return (this.getData() & 0x8) == 0x8;
    }
    
    public void setPowered(final boolean isPowered) {
        this.setData((byte)(isPowered ? (this.getData() | 0x8) : (this.getData() & 0xFFFFFFF7)));
    }
    
    @Override
    public PoweredRail clone() {
        return (PoweredRail)super.clone();
    }
}
