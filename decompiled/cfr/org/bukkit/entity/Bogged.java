/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.Shearable;

public interface Bogged
extends AbstractSkeleton,
Shearable,
io.papermc.paper.entity.Shearable {
    @Override
    public boolean isSheared();

    @Override
    public void setSheared(boolean var1);
}

