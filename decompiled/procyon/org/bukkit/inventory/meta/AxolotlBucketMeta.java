// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Axolotl;

public interface AxolotlBucketMeta extends ItemMeta
{
    @NotNull
    Axolotl.Variant getVariant();
    
    void setVariant(@NotNull final Axolotl.Variant p0);
    
    boolean hasVariant();
    
    @NotNull
    AxolotlBucketMeta clone();
}
