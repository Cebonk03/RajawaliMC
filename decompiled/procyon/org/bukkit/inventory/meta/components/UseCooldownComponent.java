// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.jetbrains.annotations.Nullable;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface UseCooldownComponent extends ConfigurationSerializable
{
    float getCooldownSeconds();
    
    void setCooldownSeconds(final float p0);
    
    @Nullable
    NamespacedKey getCooldownGroup();
    
    void setCooldownGroup(@Nullable final NamespacedKey p0);
}
