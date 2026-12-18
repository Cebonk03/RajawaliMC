// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.OfflinePlayer;

public interface Score
{
    @Deprecated(since = "1.7.8")
    @NotNull
    OfflinePlayer getPlayer();
    
    @NotNull
    String getEntry();
    
    @NotNull
    Objective getObjective();
    
    int getScore();
    
    void setScore(final int p0);
    
    boolean isScoreSet();
    
    @Nullable
    Scoreboard getScoreboard();
    
    void resetScore() throws IllegalStateException;
    
    boolean isTriggerable();
    
    void setTriggerable(final boolean p0);
    
    @Nullable
    Component customName();
    
    void customName(final Component p0);
    
    @Nullable
    NumberFormat numberFormat();
    
    void numberFormat(@Nullable final NumberFormat p0);
}
