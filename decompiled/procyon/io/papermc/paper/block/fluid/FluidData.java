// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.fluid;

import org.bukkit.util.Vector;
import org.bukkit.Location;
import org.bukkit.Fluid;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface FluidData extends Cloneable
{
    Fluid getFluidType();
    
    FluidData clone();
    
    Vector computeFlowDirection(final Location p0);
    
    int getLevel();
    
    float computeHeight(final Location p0);
    
    boolean isSource();
}
