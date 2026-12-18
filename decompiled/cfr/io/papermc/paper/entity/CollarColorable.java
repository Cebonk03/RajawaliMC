/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import org.bukkit.DyeColor;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CollarColorable
extends LivingEntity {
    public DyeColor getCollarColor();

    public void setCollarColor(DyeColor var1);
}

