// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.GrassSpecies;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class LongGrass extends MaterialData
{
    public LongGrass() {
        super(Material.LEGACY_LONG_GRASS);
    }
    
    public LongGrass(final GrassSpecies species) {
        this();
        this.setSpecies(species);
    }
    
    public LongGrass(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public LongGrass(final Material type, final byte data) {
        super(type, data);
    }
    
    public GrassSpecies getSpecies() {
        return GrassSpecies.getByData(this.getData());
    }
    
    public void setSpecies(final GrassSpecies species) {
        this.setData(species.getData());
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getSpecies()) + " " + super.toString();
    }
    
    @Override
    public LongGrass clone() {
        return (LongGrass)super.clone();
    }
}
