/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface FlowerBed
extends Directional {
    public int getFlowerAmount();

    public void setFlowerAmount(int var1);

    public int getMinimumFlowerAmount();

    public int getMaximumFlowerAmount();
}

