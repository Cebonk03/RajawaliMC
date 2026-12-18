/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import net.kyori.adventure.util.TriState;
import org.bukkit.Location;
import org.bukkit.entity.Animals;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Bee
extends Animals {
    @Nullable
    public Location getHive();

    public void setHive(@Nullable Location var1);

    @Nullable
    public Location getFlower();

    public void setFlower(@Nullable Location var1);

    public boolean hasNectar();

    public void setHasNectar(boolean var1);

    public boolean hasStung();

    public void setHasStung(boolean var1);

    public int getAnger();

    public void setAnger(int var1);

    public int getCannotEnterHiveTicks();

    public void setCannotEnterHiveTicks(int var1);

    public void setRollingOverride(@NotNull TriState var1);

    @NotNull
    public TriState getRollingOverride();

    public boolean isRolling();

    public void setCropsGrownSincePollination(int var1);

    public int getCropsGrownSincePollination();

    public void setTicksSincePollination(int var1);

    public int getTicksSincePollination();

    public void setTimeSinceSting(@NonNegative int var1);

    public int getTimeSinceSting();
}

