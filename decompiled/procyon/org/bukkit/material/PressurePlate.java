// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class PressurePlate extends MaterialData implements PressureSensor
{
    public PressurePlate() {
        super(Material.LEGACY_WOOD_PLATE);
    }
    
    public PressurePlate(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public PressurePlate(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPressed() {
        return this.getData() == 1;
    }
    
    @Override
    public String toString() {
        return super.toString() + (this.isPressed() ? " PRESSED" : "");
    }
    
    @Override
    public PressurePlate clone() {
        return (PressurePlate)super.clone();
    }
}
