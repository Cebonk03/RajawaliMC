/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Monster;

public interface Endermite
extends Monster {
    @Deprecated(since="1.17", forRemoval=true)
    public boolean isPlayerSpawned();

    @Deprecated(since="1.17", forRemoval=true)
    public void setPlayerSpawned(boolean var1);

    public void setLifetimeTicks(int var1);

    public int getLifetimeTicks();
}

