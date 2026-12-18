/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Ageable;
import org.bukkit.entity.Monster;

public interface Zoglin
extends Monster,
Ageable {
    @Deprecated(since="1.6.2")
    public boolean isBaby();

    @Deprecated(since="1.16.2")
    public void setBaby(boolean var1);
}

