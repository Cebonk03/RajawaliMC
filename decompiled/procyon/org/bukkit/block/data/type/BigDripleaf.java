// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;

public interface BigDripleaf extends Dripleaf
{
    @NotNull
    Tilt getTilt();
    
    void setTilt(@NotNull final Tilt p0);
    
    public enum Tilt
    {
        NONE, 
        UNSTABLE, 
        PARTIAL, 
        FULL;
    }
}
