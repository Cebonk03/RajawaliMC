// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

abstract class CraftScoreboardComponent
{
    private final CraftScoreboard scoreboard;
    
    CraftScoreboardComponent(final CraftScoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }
    
    public CraftScoreboard getScoreboard() {
        return this.scoreboard;
    }
    
    abstract void checkState();
    
    abstract void unregister();
}
