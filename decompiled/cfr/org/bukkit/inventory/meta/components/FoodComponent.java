/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public interface FoodComponent
extends ConfigurationSerializable {
    public int getNutrition();

    public void setNutrition(int var1);

    public float getSaturation();

    public void setSaturation(float var1);

    public boolean canAlwaysEat();

    public void setCanAlwaysEat(boolean var1);
}

