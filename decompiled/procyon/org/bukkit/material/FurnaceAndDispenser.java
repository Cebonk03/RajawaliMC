// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class FurnaceAndDispenser extends DirectionalContainer
{
    public FurnaceAndDispenser(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public FurnaceAndDispenser(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public FurnaceAndDispenser clone() {
        return (FurnaceAndDispenser)super.clone();
    }
}
