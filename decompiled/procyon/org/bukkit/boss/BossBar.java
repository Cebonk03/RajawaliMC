// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.boss;

import java.util.List;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface BossBar
{
    @NotNull
    String getTitle();
    
    void setTitle(@Nullable final String p0);
    
    @NotNull
    BarColor getColor();
    
    void setColor(@NotNull final BarColor p0);
    
    @NotNull
    BarStyle getStyle();
    
    void setStyle(@NotNull final BarStyle p0);
    
    void removeFlag(@NotNull final BarFlag p0);
    
    void addFlag(@NotNull final BarFlag p0);
    
    boolean hasFlag(@NotNull final BarFlag p0);
    
    void setProgress(final double p0);
    
    double getProgress();
    
    void addPlayer(@NotNull final Player p0);
    
    void removePlayer(@NotNull final Player p0);
    
    void removeAll();
    
    @NotNull
    List<Player> getPlayers();
    
    void setVisible(final boolean p0);
    
    boolean isVisible();
    
    @Deprecated(since = "1.9")
    void show();
    
    @Deprecated(since = "1.9")
    void hide();
}
