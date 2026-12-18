/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.inventory.LlamaInventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Llama
extends ChestedHorse,
RangedEntity {
    @NotNull
    public Color getColor();

    public void setColor(@NotNull Color var1);

    public int getStrength();

    public void setStrength(int var1);

    @Override
    @NotNull
    public LlamaInventory getInventory();

    public boolean inCaravan();

    public void joinCaravan(@NotNull Llama var1);

    public void leaveCaravan();

    @Nullable
    public Llama getCaravanHead();

    public boolean hasCaravanTail();

    @Nullable
    public Llama getCaravanTail();

    public static enum Color {
        CREAMY,
        WHITE,
        BROWN,
        GRAY;

    }
}

