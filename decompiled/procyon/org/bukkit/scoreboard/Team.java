// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import java.util.Collection;
import java.util.List;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.bukkit.OfflinePlayer;
import java.util.Set;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.audience.ForwardingAudience;

public interface Team extends ForwardingAudience
{
    @NotNull
    String getName();
    
    Component displayName();
    
    void displayName(final Component p0);
    
    Component prefix();
    
    void prefix(final Component p0);
    
    Component suffix();
    
    void suffix(final Component p0);
    
    boolean hasColor();
    
    TextColor color();
    
    void color(final NamedTextColor p0);
    
    @Deprecated
    @NotNull
    String getDisplayName();
    
    @Deprecated
    void setDisplayName(@NotNull final String p0);
    
    @Deprecated
    @NotNull
    String getPrefix();
    
    @Deprecated
    void setPrefix(@NotNull final String p0);
    
    @Deprecated
    @NotNull
    String getSuffix();
    
    @Deprecated
    void setSuffix(@NotNull final String p0);
    
    @Deprecated
    @NotNull
    ChatColor getColor();
    
    @Deprecated
    void setColor(@NotNull final ChatColor p0);
    
    boolean allowFriendlyFire();
    
    void setAllowFriendlyFire(final boolean p0);
    
    boolean canSeeFriendlyInvisibles();
    
    void setCanSeeFriendlyInvisibles(final boolean p0);
    
    @Deprecated(since = "1.9")
    @NotNull
    NameTagVisibility getNameTagVisibility();
    
    @Deprecated(since = "1.9")
    void setNameTagVisibility(@NotNull final NameTagVisibility p0);
    
    @Deprecated(since = "1.8.6")
    @NotNull
    Set<OfflinePlayer> getPlayers();
    
    @NotNull
    Set<String> getEntries();
    
    int getSize();
    
    @Nullable
    Scoreboard getScoreboard();
    
    void addPlayer(@NotNull final OfflinePlayer p0);
    
    void addEntry(@NotNull final String p0);
    
    default void addEntities(@NotNull final Entity... entities) {
        this.addEntities(List.of(entities));
    }
    
    void addEntities(@NotNull final Collection<Entity> p0) throws IllegalStateException, IllegalArgumentException;
    
    default void addEntries(@NotNull final String... entries) throws IllegalStateException, IllegalArgumentException {
        this.addEntries(List.of(entries));
    }
    
    void addEntries(@NotNull final Collection<String> p0) throws IllegalStateException, IllegalArgumentException;
    
    boolean removePlayer(@NotNull final OfflinePlayer p0);
    
    boolean removeEntry(@NotNull final String p0);
    
    default boolean removeEntities(@NotNull final Entity... entities) throws IllegalStateException, IllegalArgumentException {
        return this.removeEntities(List.of(entities));
    }
    
    boolean removeEntities(@NotNull final Collection<Entity> p0) throws IllegalStateException, IllegalArgumentException;
    
    default boolean removeEntries(@NotNull final String... entries) throws IllegalStateException, IllegalArgumentException {
        return this.removeEntries(List.of(entries));
    }
    
    boolean removeEntries(@NotNull final Collection<String> p0) throws IllegalStateException, IllegalArgumentException;
    
    void unregister();
    
    boolean hasPlayer(@NotNull final OfflinePlayer p0);
    
    boolean hasEntry(@NotNull final String p0);
    
    @NotNull
    OptionStatus getOption(@NotNull final Option p0);
    
    void setOption(@NotNull final Option p0, @NotNull final OptionStatus p1);
    
    void addEntity(@NotNull final Entity p0) throws IllegalStateException, IllegalArgumentException;
    
    boolean removeEntity(@NotNull final Entity p0) throws IllegalStateException, IllegalArgumentException;
    
    boolean hasEntity(@NotNull final Entity p0) throws IllegalStateException, IllegalArgumentException;
    
    public enum Option
    {
        NAME_TAG_VISIBILITY, 
        DEATH_MESSAGE_VISIBILITY, 
        COLLISION_RULE;
    }
    
    public enum OptionStatus
    {
        ALWAYS, 
        NEVER, 
        FOR_OTHER_TEAMS, 
        FOR_OWN_TEAM;
    }
}
