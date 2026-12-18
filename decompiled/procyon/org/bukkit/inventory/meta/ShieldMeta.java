// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.Nullable;
import org.bukkit.DyeColor;

public interface ShieldMeta extends BannerMeta
{
    @Nullable
    DyeColor getBaseColor();
    
    void setBaseColor(@Nullable final DyeColor p0);
}
