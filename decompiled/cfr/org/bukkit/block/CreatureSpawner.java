/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.block.TileState;
import org.bukkit.spawner.Spawner;
import org.jetbrains.annotations.Nullable;

public interface CreatureSpawner
extends TileState,
Spawner {
    @Deprecated(since="1.11.2")
    public void setCreatureTypeByName(@Nullable String var1);

    @Deprecated(since="1.11.2")
    @Nullable
    public String getCreatureTypeName();
}

