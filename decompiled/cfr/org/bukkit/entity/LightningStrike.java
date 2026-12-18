/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface LightningStrike
extends Entity {
    public boolean isEffect();

    @Deprecated
    public int getFlashes();

    @Deprecated
    public void setFlashes(int var1);

    public int getLifeTicks();

    public void setLifeTicks(int var1);

    @Nullable
    public Player getCausingPlayer();

    public void setCausingPlayer(@Nullable Player var1);

    @Override
    @Deprecated(forRemoval=true)
    @NotNull
    public Spigot spigot();

    public int getFlashCount();

    public void setFlashCount(int var1);

    @Nullable
    public Entity getCausingEntity();

    @Deprecated(forRemoval=true)
    public static class Spigot
    extends Entity.Spigot {
        private static transient /* synthetic */ String smGboaYtHN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Deprecated(since="1.20.4", forRemoval=true)
        public boolean isSilent() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}

