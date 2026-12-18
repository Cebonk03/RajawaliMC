// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Directional;

public interface Comparator extends Directional, Powerable
{
    @NotNull
    Mode getMode();
    
    void setMode(@NotNull final Mode p0);
    
    public enum Mode
    {
        COMPARE, 
        SUBTRACT;
    }
}
