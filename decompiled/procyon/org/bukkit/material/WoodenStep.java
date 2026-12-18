// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.TreeSpecies;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class WoodenStep extends Wood
{
    protected static final Material DEFAULT_TYPE;
    protected static final boolean DEFAULT_INVERTED = false;
    
    public WoodenStep() {
        this(WoodenStep.DEFAULT_SPECIES, false);
    }
    
    public WoodenStep(final TreeSpecies species) {
        this(species, false);
    }
    
    public WoodenStep(final TreeSpecies species, final boolean inv) {
        super(WoodenStep.DEFAULT_TYPE, species);
        this.setInverted(inv);
    }
    
    @Deprecated(since = "1.6.2")
    public WoodenStep(final Material type, final byte data) {
        super(type, data);
    }
    
    public boolean isInverted() {
        return (this.getData() & 0x8) != 0x0;
    }
    
    public void setInverted(final boolean inv) {
        int dat = this.getData() & 0x7;
        if (inv) {
            dat |= 0x8;
        }
        this.setData((byte)dat);
    }
    
    @Override
    public WoodenStep clone() {
        return (WoodenStep)super.clone();
    }
    
    @Override
    public String toString() {
        return super.toString() + " " + String.valueOf(this.getSpecies()) + (this.isInverted() ? " inverted" : "");
    }
    
    static {
        DEFAULT_TYPE = Material.LEGACY_WOOD_STEP;
    }
}
