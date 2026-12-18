// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.FireworkEffect;

public interface FireworkEffectMeta extends ItemMeta
{
    void setEffect(@Nullable final FireworkEffect p0);
    
    boolean hasEffect();
    
    @Nullable
    FireworkEffect getEffect();
    
    @NotNull
    FireworkEffectMeta clone();
}
