// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface ExperienceOrb extends Entity
{
    int getExperience();
    
    void setExperience(final int p0);
    
    int getCount();
    
    void setCount(final int p0);
    
    @Deprecated
    default boolean isFromBottle() {
        return this.getSpawnReason() == SpawnReason.EXP_BOTTLE;
    }
    
    @Nullable
    UUID getTriggerEntityId();
    
    @Nullable
    UUID getSourceEntityId();
    
    @NotNull
    SpawnReason getSpawnReason();
    
    public enum SpawnReason
    {
        PLAYER_DEATH, 
        ENTITY_DEATH, 
        FURNACE, 
        BREED, 
        VILLAGER_TRADE, 
        FISHING, 
        BLOCK_BREAK, 
        CUSTOM, 
        EXP_BOTTLE, 
        GRINDSTONE, 
        UNKNOWN;
    }
}
