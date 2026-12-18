// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.EntitySnapshot;
import org.jetbrains.annotations.Contract;
import org.bukkit.entity.EntityType;

public interface SpawnEggMeta extends ItemMeta
{
    @Deprecated(since = "1.13", forRemoval = true)
    @Contract("-> fail")
    EntityType getSpawnedType();
    
    @Deprecated(since = "1.13", forRemoval = true)
    @Contract("_ -> fail")
    void setSpawnedType(final EntityType p0);
    
    @Nullable
    EntitySnapshot getSpawnedEntity();
    
    void setSpawnedEntity(@NotNull final EntitySnapshot p0);
    
    @Nullable
    EntityType getCustomSpawnedType();
    
    void setCustomSpawnedType(@Nullable final EntityType p0);
    
    @NotNull
    SpawnEggMeta clone();
}
