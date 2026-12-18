// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface FoodComponent extends ConfigurationSerializable
{
    int getNutrition();
    
    void setNutrition(final int p0);
    
    float getSaturation();
    
    void setSaturation(final float p0);
    
    boolean canAlwaysEat();
    
    void setCanAlwaysEat(final boolean p0);
}
