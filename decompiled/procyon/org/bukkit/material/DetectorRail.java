// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class DetectorRail extends ExtendedRails implements PressureSensor
{
    public DetectorRail() {
        super(Material.LEGACY_DETECTOR_RAIL);
    }
    
    public DetectorRail(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public DetectorRail(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPressed() {
        return (this.getData() & 0x8) == 0x8;
    }
    
    public void setPressed(final boolean isPressed) {
        this.setData((byte)(isPressed ? (this.getData() | 0x8) : (this.getData() & 0xFFFFFFF7)));
    }
    
    @Override
    public DetectorRail clone() {
        return (DetectorRail)super.clone();
    }
}
