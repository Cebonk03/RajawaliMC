// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.entity.Entity;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public interface Objective
{
    @NotNull
    String getName();
    
    Component displayName();
    
    void displayName(final Component p0);
    
    @Deprecated
    @NotNull
    String getDisplayName();
    
    @Deprecated
    void setDisplayName(@NotNull final String p0);
    
    @Deprecated(since = "1.19.2")
    @NotNull
    String getCriteria();
    
    @NotNull
    Criteria getTrackedCriteria();
    
    boolean isModifiable();
    
    @Nullable
    Scoreboard getScoreboard();
    
    void unregister();
    
    void setDisplaySlot(@Nullable final DisplaySlot p0);
    
    @Nullable
    DisplaySlot getDisplaySlot();
    
    void setRenderType(@NotNull final RenderType p0);
    
    @NotNull
    RenderType getRenderType();
    
    @NotNull
    Score getScore(@NotNull final OfflinePlayer p0);
    
    @NotNull
    Score getScore(@NotNull final String p0);
    
    @NotNull
    Score getScoreFor(@NotNull final Entity p0) throws IllegalArgumentException, IllegalStateException;
    
    boolean willAutoUpdateDisplay();
    
    void setAutoUpdateDisplay(final boolean p0);
    
    @Nullable
    NumberFormat numberFormat();
    
    void numberFormat(@Nullable final NumberFormat p0);
}
