// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.Set;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface BanList<T>
{
    @Deprecated(since = "1.20.1")
    @Nullable
     <E extends BanEntry<? super T>> E getBanEntry(@NotNull final String p0);
    
    @Nullable
    BanEntry<T> getBanEntry(@NotNull final T p0);
    
    @Deprecated(since = "1.20.1")
    @Nullable
     <E extends BanEntry<? super T>> E addBan(@NotNull final String p0, @Nullable final String p1, @Nullable final Date p2, @Nullable final String p3);
    
    @Nullable
    BanEntry<T> addBan(@NotNull final T p0, @Nullable final String p1, @Nullable final Date p2, @Nullable final String p3);
    
    @Nullable
    BanEntry<T> addBan(@NotNull final T p0, @Nullable final String p1, @Nullable final Instant p2, @Nullable final String p3);
    
    @Nullable
    BanEntry<T> addBan(@NotNull final T p0, @Nullable final String p1, @Nullable final Duration p2, @Nullable final String p3);
    
    @Deprecated(since = "1.20.1")
    @NotNull
    Set<BanEntry> getBanEntries();
    
    @NotNull
     <E extends BanEntry<? super T>> Set<E> getEntries();
    
    boolean isBanned(@NotNull final T p0);
    
    @Deprecated(since = "1.20.1")
    boolean isBanned(@NotNull final String p0);
    
    void pardon(@NotNull final T p0);
    
    @Deprecated(since = "1.20.1")
    void pardon(@NotNull final String p0);
    
    @Deprecated(since = "1.20.4")
    public enum Type
    {
        @Deprecated(since = "1.20.1")
        NAME, 
        IP, 
        PROFILE;
    }
}
