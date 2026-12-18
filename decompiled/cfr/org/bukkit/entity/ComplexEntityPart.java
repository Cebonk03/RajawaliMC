/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.ComplexLivingEntity;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface ComplexEntityPart
extends Entity {
    @NotNull
    public ComplexLivingEntity getParent();
}

