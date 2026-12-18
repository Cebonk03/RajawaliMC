// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.spawner.Spawner;

public interface CreatureSpawner extends TileState, Spawner
{
    @Deprecated(since = "1.11.2")
    void setCreatureTypeByName(@Nullable final String p0);
    
    @Deprecated(since = "1.11.2")
    @Nullable
    String getCreatureTypeName();
}
