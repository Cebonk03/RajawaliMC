// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Lightable;
import org.bukkit.block.data.Directional;

public interface Campfire extends Directional, Lightable, Waterlogged
{
    boolean isSignalFire();
    
    void setSignalFire(final boolean p0);
}
