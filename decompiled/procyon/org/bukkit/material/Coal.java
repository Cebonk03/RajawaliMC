// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.CoalType;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Coal extends MaterialData
{
    public Coal() {
        super(Material.LEGACY_COAL);
    }
    
    public Coal(final CoalType type) {
        this();
        this.setType(type);
    }
    
    public Coal(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Coal(final Material type, final byte data) {
        super(type, data);
    }
    
    public CoalType getType() {
        return CoalType.getByData(this.getData());
    }
    
    public void setType(final CoalType type) {
        this.setData(type.getData());
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getType()) + " " + super.toString();
    }
    
    @Override
    public Coal clone() {
        return (Coal)super.clone();
    }
}
