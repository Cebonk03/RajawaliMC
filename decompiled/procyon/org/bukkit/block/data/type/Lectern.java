// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Directional;

public interface Lectern extends Directional, Powerable
{
    boolean hasBook();
    
    void setHasBook(final boolean p0);
}
