/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Zombie;
import org.jetbrains.annotations.Contract;

public interface PigZombie
extends Zombie {
    public int getAnger();

    public void setAnger(int var1);

    public void setAngry(boolean var1);

    public boolean isAngry();

    @Override
    @Contract(value="-> false")
    public boolean isConverting();

    @Override
    @Contract(value="-> fail")
    public int getConversionTime();

    @Override
    @Contract(value="_ -> fail")
    public void setConversionTime(int var1);
}

