// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.ban;

import java.time.Duration;
import java.time.Instant;
import org.bukkit.BanEntry;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.BanList;

public interface ProfileBanList extends BanList<PlayerProfile>
{
    @Deprecated
    @Nullable
     <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull final org.bukkit.profile.PlayerProfile p0, @Nullable final String p1, @Nullable final Date p2, @Nullable final String p3);
    
    @Nullable
    BanEntry<PlayerProfile> addBan(final PlayerProfile p0, @Nullable final String p1, @Nullable final Date p2, @Nullable final String p3);
    
    @Deprecated
    @Nullable
     <E extends BanEntry<? super PlayerProfile>> E getBanEntry(@NotNull final org.bukkit.profile.PlayerProfile p0);
    
    @Deprecated
    boolean isBanned(@NotNull final org.bukkit.profile.PlayerProfile p0);
    
    @Deprecated
    void pardon(@NotNull final org.bukkit.profile.PlayerProfile p0);
    
    @Deprecated
    @Nullable
     <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull final org.bukkit.profile.PlayerProfile p0, @Nullable final String p1, @Nullable final Instant p2, @Nullable final String p3);
    
    @Deprecated
    @Nullable
     <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull final org.bukkit.profile.PlayerProfile p0, @Nullable final String p1, @Nullable final Duration p2, @Nullable final String p3);
}
