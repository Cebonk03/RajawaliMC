// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import org.jetbrains.annotations.NotNull;

public interface FaceAttachable extends BlockData
{
    @NotNull
    AttachedFace getAttachedFace();
    
    void setAttachedFace(@NotNull final AttachedFace p0);
    
    public enum AttachedFace
    {
        FLOOR, 
        WALL, 
        CEILING;
    }
}
