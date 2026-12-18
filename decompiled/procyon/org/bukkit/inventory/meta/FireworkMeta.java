// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.FireworkEffect;

public interface FireworkMeta extends ItemMeta
{
    void addEffect(@NotNull final FireworkEffect p0) throws IllegalArgumentException;
    
    void addEffects(@NotNull final FireworkEffect... p0) throws IllegalArgumentException;
    
    void addEffects(@NotNull final Iterable<FireworkEffect> p0) throws IllegalArgumentException;
    
    @NotNull
    List<FireworkEffect> getEffects();
    
    int getEffectsSize();
    
    void removeEffect(final int p0) throws IndexOutOfBoundsException;
    
    void clearEffects();
    
    boolean hasEffects();
    
    boolean hasPower();
    
    int getPower();
    
    void setPower(final int p0) throws IllegalArgumentException;
    
    @NotNull
    FireworkMeta clone();
}
