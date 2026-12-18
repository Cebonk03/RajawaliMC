// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.bukkit.DyeColor;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.LivingEntity;

@NullMarked
public interface CollarColorable extends LivingEntity
{
    DyeColor getCollarColor();
    
    void setCollarColor(final DyeColor p0);
}
