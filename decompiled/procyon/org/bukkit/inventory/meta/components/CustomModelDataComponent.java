// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface CustomModelDataComponent extends ConfigurationSerializable
{
    @NotNull
    List<Float> getFloats();
    
    void setFloats(@NotNull final List<Float> p0);
    
    @NotNull
    List<Boolean> getFlags();
    
    void setFlags(@NotNull final List<Boolean> p0);
    
    @NotNull
    List<String> getStrings();
    
    void setStrings(@NotNull final List<String> p0);
    
    @NotNull
    List<Color> getColors();
    
    void setColors(@NotNull final List<Color> p0);
}
