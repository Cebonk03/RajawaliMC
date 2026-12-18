/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import io.papermc.paper.entity.Shearable;
import org.bukkit.entity.Golem;

public interface Snowman
extends Golem,
RangedEntity,
Shearable {
    public boolean isDerp();

    public void setDerp(boolean var1);
}

