// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.TreeSpecies;

@Deprecated(since = "1.13", forRemoval = true)
public class Sapling extends Wood
{
    public Sapling() {
        this(Sapling.DEFAULT_SPECIES);
    }
    
    public Sapling(final TreeSpecies species) {
        this(species, false);
    }
    
    public Sapling(final TreeSpecies species, final boolean isInstantGrowable) {
        this(Material.LEGACY_SAPLING, species, isInstantGrowable);
    }
    
    public Sapling(final Material type) {
        this(type, Sapling.DEFAULT_SPECIES, false);
    }
    
    public Sapling(final Material type, final TreeSpecies species) {
        this(type, species, false);
    }
    
    public Sapling(final Material type, final TreeSpecies species, final boolean isInstantGrowable) {
        super(type, species);
        this.setIsInstantGrowable(isInstantGrowable);
    }
    
    @Deprecated(since = "1.9")
    public Sapling(final Material type, final byte data) {
        super(type, data);
    }
    
    public boolean isInstantGrowable() {
        return (this.getData() & 0x8) == 0x8;
    }
    
    public void setIsInstantGrowable(final boolean isInstantGrowable) {
        this.setData(isInstantGrowable ? ((byte)((this.getData() & 0x7) | 0x8)) : ((byte)(this.getData() & 0x7)));
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getSpecies()) + " " + (this.isInstantGrowable() ? " IS_INSTANT_GROWABLE " : "") + " " + super.toString();
    }
    
    @Override
    public Sapling clone() {
        return (Sapling)super.clone();
    }
}
