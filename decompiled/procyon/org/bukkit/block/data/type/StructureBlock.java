// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;

public interface StructureBlock extends BlockData
{
    @NotNull
    Mode getMode();
    
    void setMode(@NotNull final Mode p0);
    
    public enum Mode
    {
        SAVE, 
        LOAD, 
        CORNER, 
        DATA;
    }
}
