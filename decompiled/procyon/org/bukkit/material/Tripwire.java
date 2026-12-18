// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Tripwire extends MaterialData
{
    public Tripwire() {
        super(Material.LEGACY_TRIPWIRE);
    }
    
    @Deprecated(since = "1.6.2")
    public Tripwire(final Material type, final byte data) {
        super(type, data);
    }
    
    public boolean isActivated() {
        return (this.getData() & 0x4) != 0x0;
    }
    
    public void setActivated(final boolean act) {
        int dat = this.getData() & 0xB;
        if (act) {
            dat |= 0x4;
        }
        this.setData((byte)dat);
    }
    
    public boolean isObjectTriggering() {
        return (this.getData() & 0x1) != 0x0;
    }
    
    public void setObjectTriggering(final boolean trig) {
        int dat = this.getData() & 0xE;
        if (trig) {
            dat |= 0x1;
        }
        this.setData((byte)dat);
    }
    
    @Override
    public Tripwire clone() {
        return (Tripwire)super.clone();
    }
    
    @Override
    public String toString() {
        return super.toString() + (this.isActivated() ? " Activated" : "") + (this.isObjectTriggering() ? " Triggered" : "");
    }
}
