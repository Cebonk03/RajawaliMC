/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Ageable;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Villager;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public interface Zombie
extends Monster,
Ageable {
    @Deprecated(since="1.16.2")
    public boolean isBaby();

    @Deprecated(since="1.16.2")
    public void setBaby(boolean var1);

    @Deprecated(since="1.10.2", forRemoval=true)
    public boolean isVillager();

    @Deprecated(since="1.9", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setVillager(boolean var1);

    @Deprecated(since="1.10.2", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setVillagerProfession(Villager.Profession var1);

    @Deprecated(since="1.10.2", forRemoval=true)
    @Nullable
    @Contract(value="-> null")
    public Villager.Profession getVillagerProfession();

    public boolean isConverting();

    public int getConversionTime();

    public void setConversionTime(int var1);

    public boolean canBreakDoors();

    public void setCanBreakDoors(boolean var1);

    public boolean isDrowning();

    @Deprecated
    public void startDrowning(int var1);

    public void stopDrowning();

    @Deprecated
    public void setArmsRaised(boolean var1);

    @Deprecated
    public boolean isArmsRaised();

    public boolean shouldBurnInDay();

    public void setShouldBurnInDay(boolean var1);

    @Deprecated(since="1.21.2", forRemoval=true)
    public boolean supportsBreakingDoors();
}

