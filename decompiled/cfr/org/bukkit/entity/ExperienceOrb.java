/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ExperienceOrb
extends Entity {
    public int getExperience();

    public void setExperience(int var1);

    public int getCount();

    public void setCount(int var1);

    @Deprecated
    default public boolean isFromBottle() {
        return this.getSpawnReason() == SpawnReason.EXP_BOTTLE;
    }

    @Nullable
    public UUID getTriggerEntityId();

    @Nullable
    public UUID getSourceEntityId();

    @NotNull
    public SpawnReason getSpawnReason();

    public static enum SpawnReason {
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

