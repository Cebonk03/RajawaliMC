// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Evoker extends Spellcaster
{
    @Deprecated(since = "1.11.2")
    @NotNull
    Spell getCurrentSpell();
    
    @Deprecated(since = "1.11.2")
    void setCurrentSpell(@Nullable final Spell p0);
    
    @Nullable
    Sheep getWololoTarget();
    
    void setWololoTarget(@Nullable final Sheep p0);
    
    @Deprecated(since = "1.11.2")
    public enum Spell
    {
        NONE, 
        SUMMON, 
        FANGS, 
        WOLOLO, 
        DISAPPEAR, 
        BLINDNESS;
    }
}
