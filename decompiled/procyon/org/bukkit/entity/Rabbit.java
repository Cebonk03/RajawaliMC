// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;

public interface Rabbit extends Animals
{
    @NotNull
    Type getRabbitType();
    
    void setRabbitType(@NotNull final Type p0);
    
    void setMoreCarrotTicks(final int p0);
    
    int getMoreCarrotTicks();
    
    public enum Type
    {
        BROWN, 
        WHITE, 
        BLACK, 
        BLACK_AND_WHITE, 
        GOLD, 
        SALT_AND_PEPPER, 
        THE_KILLER_BUNNY;
    }
}
