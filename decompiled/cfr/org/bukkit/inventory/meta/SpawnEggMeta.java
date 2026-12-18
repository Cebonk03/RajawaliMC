/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SpawnEggMeta
extends ItemMeta {
    @Deprecated(since="1.13", forRemoval=true)
    @Contract(value="-> fail")
    public EntityType getSpawnedType();

    @Deprecated(since="1.13", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setSpawnedType(EntityType var1);

    @Nullable
    public EntitySnapshot getSpawnedEntity();

    public void setSpawnedEntity(@NotNull EntitySnapshot var1);

    @Nullable
    public EntityType getCustomSpawnedType();

    public void setCustomSpawnedType(@Nullable EntityType var1);

    @Override
    @NotNull
    public SpawnEggMeta clone();
}

