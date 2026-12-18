// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.SandstoneType;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Sandstone extends MaterialData
{
    public Sandstone() {
        super(Material.LEGACY_SANDSTONE);
    }
    
    public Sandstone(final SandstoneType type) {
        this();
        this.setType(type);
    }
    
    public Sandstone(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Sandstone(final Material type, final byte data) {
        super(type, data);
    }
    
    public SandstoneType getType() {
        return SandstoneType.getByData(this.getData());
    }
    
    public void setType(final SandstoneType type) {
        this.setData(type.getData());
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getType()) + " " + super.toString();
    }
    
    @Override
    public Sandstone clone() {
        return (Sandstone)super.clone();
    }
}
