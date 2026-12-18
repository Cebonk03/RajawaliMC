// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;

public interface SculkShrieker extends TileState
{
    int getWarningLevel();
    
    void setWarningLevel(final int p0);
    
    void tryShriek(@Nullable final Player p0);
}
