/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import org.bukkit.entity.Entity;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Leashable
extends Entity {
    public boolean isLeashed();

    public Entity getLeashHolder() throws IllegalStateException;

    public boolean setLeashHolder(@Nullable Entity var1);
}

