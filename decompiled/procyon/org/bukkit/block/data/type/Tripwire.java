// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.Attachable;

public interface Tripwire extends Attachable, MultipleFacing, Powerable
{
    boolean isDisarmed();
    
    void setDisarmed(final boolean p0);
}
