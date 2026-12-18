// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class RedstoneWire extends MaterialData implements Redstone
{
    public RedstoneWire() {
        super(Material.LEGACY_REDSTONE_WIRE);
    }
    
    public RedstoneWire(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public RedstoneWire(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPowered() {
        return this.getData() > 0;
    }
    
    @Override
    public String toString() {
        return super.toString() + " " + (this.isPowered() ? "" : "NOT ") + "POWERED";
    }
    
    @Override
    public RedstoneWire clone() {
        return (RedstoneWire)super.clone();
    }
}
