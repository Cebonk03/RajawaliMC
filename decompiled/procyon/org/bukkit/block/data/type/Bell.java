// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Directional;

public interface Bell extends Directional, Powerable
{
    @NotNull
    Attachment getAttachment();
    
    void setAttachment(@NotNull final Attachment p0);
    
    public enum Attachment
    {
        FLOOR, 
        CEILING, 
        SINGLE_WALL, 
        DOUBLE_WALL;
    }
}
