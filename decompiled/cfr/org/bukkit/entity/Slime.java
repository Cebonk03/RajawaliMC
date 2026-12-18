/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Enemy;
import org.bukkit.entity.Mob;

public interface Slime
extends Mob,
Enemy {
    public int getSize();

    public void setSize(int var1);

    public boolean canWander();

    public void setWander(boolean var1);
}

