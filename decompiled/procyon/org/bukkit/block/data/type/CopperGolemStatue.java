// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.BlockData;

@NullMarked
public interface CopperGolemStatue extends BlockData, Directional, Waterlogged
{
    Pose getCopperGolemPose();
    
    void setCopperGolemPose(final Pose p0);
    
    public enum Pose
    {
        STANDING, 
        SITTING, 
        RUNNING, 
        STAR;
    }
}
