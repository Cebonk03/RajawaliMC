// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Cauldron extends MaterialData
{
    private static final int CAULDRON_FULL = 3;
    private static final int CAULDRON_EMPTY = 0;
    
    public Cauldron() {
        super(Material.LEGACY_CAULDRON);
    }
    
    @Deprecated(since = "1.6.2")
    public Cauldron(final Material type, final byte data) {
        super(type, data);
    }
    
    @Deprecated(since = "1.6.2")
    public Cauldron(final byte data) {
        super(Material.LEGACY_CAULDRON, data);
    }
    
    public boolean isFull() {
        return this.getData() >= 3;
    }
    
    public boolean isEmpty() {
        return this.getData() <= 0;
    }
    
    @Override
    public String toString() {
        return (this.isEmpty() ? "EMPTY" : (this.isFull() ? "FULL" : (this.getData() + "/3 FULL"))) + " CAULDRON";
    }
    
    @Override
    public Cauldron clone() {
        return (Cauldron)super.clone();
    }
}
