// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.DyeColor;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Dye extends MaterialData implements Colorable
{
    public Dye() {
        super(Material.LEGACY_INK_SACK);
    }
    
    public Dye(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Dye(final Material type, final byte data) {
        super(type, data);
    }
    
    public Dye(final DyeColor color) {
        super(Material.LEGACY_INK_SACK, color.getDyeData());
    }
    
    @Override
    public DyeColor getColor() {
        return DyeColor.getByDyeData(this.getData());
    }
    
    @Override
    public void setColor(final DyeColor color) {
        this.setData(color.getDyeData());
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getColor()) + " DYE(" + this.getData();
    }
    
    @Override
    public Dye clone() {
        return (Dye)super.clone();
    }
}
