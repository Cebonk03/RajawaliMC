/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Creature;

public interface Ageable
extends Creature {
    public int getAge();

    public void setAge(int var1);

    @Deprecated(since="1.16.2")
    public void setAgeLock(boolean var1);

    @Deprecated(since="1.16.2")
    public boolean getAgeLock();

    public void setBaby();

    public void setAdult();

    public boolean isAdult();

    @Deprecated(since="1.16.2")
    public boolean canBreed();

    @Deprecated(since="1.16.2")
    public void setBreed(boolean var1);
}

