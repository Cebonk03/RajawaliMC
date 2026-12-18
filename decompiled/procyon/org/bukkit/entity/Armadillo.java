// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Armadillo extends Animals
{
    State getState();
    
    void rollUp();
    
    void rollOut();
    
    public enum State
    {
        IDLE, 
        ROLLING, 
        SCARED, 
        UNROLLING;
    }
}
