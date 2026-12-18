// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.Container;

public interface Hopper extends Container
{
    public static final AABB SUCK_AABB = Block.column(16.0, 11.0, 32.0).toAabbs().get(0);
    
    default AABB getSuckAabb() {
        return Hopper.SUCK_AABB;
    }
    
    double getLevelX();
    
    double getLevelY();
    
    double getLevelZ();
    
    boolean isGridAligned();
}
