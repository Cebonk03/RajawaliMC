/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Animals;
import org.bukkit.entity.Shearable;
import org.bukkit.material.Colorable;

public interface Sheep
extends Animals,
Colorable,
Shearable,
io.papermc.paper.entity.Shearable {
    @Override
    public boolean isSheared();

    @Override
    public void setSheared(boolean var1);
}

