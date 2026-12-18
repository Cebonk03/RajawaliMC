// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.UndefinedNullability;
import org.jetbrains.annotations.Nullable;
import org.bukkit.DyeColor;

public interface Colorable
{
    @Nullable
    DyeColor getColor();
    
    void setColor(@UndefinedNullability("defined by subclass") final DyeColor p0);
}
