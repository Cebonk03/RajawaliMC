// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;

public interface Spellcaster extends Illager
{
    @NotNull
    Spell getSpell();
    
    void setSpell(@NotNull final Spell p0);
    
    public enum Spell
    {
        NONE, 
        SUMMON_VEX, 
        FANGS, 
        WOLOLO, 
        DISAPPEAR, 
        BLINDNESS;
    }
}
