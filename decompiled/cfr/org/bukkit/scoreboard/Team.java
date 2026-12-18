/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scoreboard;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Team
extends ForwardingAudience {
    @NotNull
    public String getName();

    public @NotNull Component displayName();

    public void displayName(@Nullable Component var1);

    public @NotNull Component prefix();

    public void prefix(@Nullable Component var1);

    public @NotNull Component suffix();

    public void suffix(@Nullable Component var1);

    public boolean hasColor();

    public @NotNull TextColor color();

    public void color(@Nullable NamedTextColor var1);

    @Deprecated
    @NotNull
    public String getDisplayName();

    @Deprecated
    public void setDisplayName(@NotNull String var1);

    @Deprecated
    @NotNull
    public String getPrefix();

    @Deprecated
    public void setPrefix(@NotNull String var1);

    @Deprecated
    @NotNull
    public String getSuffix();

    @Deprecated
    public void setSuffix(@NotNull String var1);

    @Deprecated
    @NotNull
    public ChatColor getColor();

    @Deprecated
    public void setColor(@NotNull ChatColor var1);

    public boolean allowFriendlyFire();

    public void setAllowFriendlyFire(boolean var1);

    public boolean canSeeFriendlyInvisibles();

    public void setCanSeeFriendlyInvisibles(boolean var1);

    @Deprecated(since="1.9")
    @NotNull
    public NameTagVisibility getNameTagVisibility();

    @Deprecated(since="1.9")
    public void setNameTagVisibility(@NotNull NameTagVisibility var1);

    @Deprecated(since="1.8.6")
    @NotNull
    public Set<OfflinePlayer> getPlayers();

    @NotNull
    public Set<String> getEntries();

    public int getSize();

    @Nullable
    public Scoreboard getScoreboard();

    public void addPlayer(@NotNull OfflinePlayer var1);

    public void addEntry(@NotNull String var1);

    default public void addEntities(Entity ... entities) {
        this.addEntities(List.of(entities));
    }

    public void addEntities(@NotNull Collection<Entity> var1) throws IllegalStateException, IllegalArgumentException;

    default public void addEntries(String ... entries) throws IllegalStateException, IllegalArgumentException {
        this.addEntries(List.of(entries));
    }

    public void addEntries(@NotNull Collection<String> var1) throws IllegalStateException, IllegalArgumentException;

    public boolean removePlayer(@NotNull OfflinePlayer var1);

    public boolean removeEntry(@NotNull String var1);

    default public boolean removeEntities(Entity ... entities) throws IllegalStateException, IllegalArgumentException {
        return this.removeEntities(List.of(entities));
    }

    public boolean removeEntities(@NotNull Collection<Entity> var1) throws IllegalStateException, IllegalArgumentException;

    default public boolean removeEntries(String ... entries) throws IllegalStateException, IllegalArgumentException {
        return this.removeEntries(List.of(entries));
    }

    public boolean removeEntries(@NotNull Collection<String> var1) throws IllegalStateException, IllegalArgumentException;

    public void unregister();

    public boolean hasPlayer(@NotNull OfflinePlayer var1);

    public boolean hasEntry(@NotNull String var1);

    @NotNull
    public OptionStatus getOption(@NotNull Option var1);

    public void setOption(@NotNull Option var1, @NotNull OptionStatus var2);

    public void addEntity(@NotNull Entity var1) throws IllegalStateException, IllegalArgumentException;

    public boolean removeEntity(@NotNull Entity var1) throws IllegalStateException, IllegalArgumentException;

    public boolean hasEntity(@NotNull Entity var1) throws IllegalStateException, IllegalArgumentException;

    public static enum OptionStatus {
        ALWAYS,
        NEVER,
        FOR_OTHER_TEAMS,
        FOR_OWN_TEAM;

    }

    public static enum Option {
        NAME_TAG_VISIBILITY,
        DEATH_MESSAGE_VISIBILITY,
        COLLISION_RULE;

    }
}

