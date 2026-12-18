/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.ban;

import com.destroystokyo.paper.profile.PlayerProfile;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ProfileBanList
extends BanList<PlayerProfile> {
    @Deprecated
    @Nullable
    public <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull org.bukkit.profile.PlayerProfile var1, @Nullable String var2, @Nullable Date var3, @Nullable String var4);

    @Override
    @Nullable
    public BanEntry<PlayerProfile> addBan(@NotNull PlayerProfile var1, @Nullable String var2, @Nullable Date var3, @Nullable String var4);

    @Deprecated
    @Nullable
    public <E extends BanEntry<? super PlayerProfile>> E getBanEntry(@NotNull org.bukkit.profile.PlayerProfile var1);

    @Override
    @Deprecated
    public boolean isBanned(@NotNull org.bukkit.profile.PlayerProfile var1);

    @Override
    @Deprecated
    public void pardon(@NotNull org.bukkit.profile.PlayerProfile var1);

    @Deprecated
    @Nullable
    public <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull org.bukkit.profile.PlayerProfile var1, @Nullable String var2, @Nullable Instant var3, @Nullable String var4);

    @Deprecated
    @Nullable
    public <E extends BanEntry<? super PlayerProfile>> E addBan(@NotNull org.bukkit.profile.PlayerProfile var1, @Nullable String var2, @Nullable Duration var3, @Nullable String var4);
}

