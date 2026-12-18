/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.ban;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import org.bukkit.BanEntry;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.craftbukkit.ban.CraftProfileBanEntry;

public class CraftProfileBanList
implements ProfileBanList {
    private final UserBanList list;
    private static transient /* synthetic */ String LOsDzJYmcF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftProfileBanList(UserBanList list) {
        this.list = list;
    }

    @Override
    public BanEntry<PlayerProfile> getBanEntry(String target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        return this.getBanEntry(CraftProfileBanList.getProfile(target));
    }

    @Override
    public BanEntry<PlayerProfile> getBanEntry(org.bukkit.profile.PlayerProfile target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        return this.getBanEntry(new NameAndId(((SharedPlayerProfile)((Object)target)).buildGameProfile()));
    }

    @Override
    public BanEntry<PlayerProfile> getBanEntry(PlayerProfile target) {
        Preconditions.checkArgument(target != null, "target cannot be null");
        return this.getBanEntry(new NameAndId(((SharedPlayerProfile)((Object)target)).buildGameProfile()));
    }

    @Override
    public BanEntry<PlayerProfile> addBan(PlayerProfile target, String reason, Date expires, String source) {
        Preconditions.checkArgument(target != null, "PlayerProfile cannot be null");
        Preconditions.checkArgument(target.getId() != null, "The PlayerProfile UUID cannot be null");
        return this.addBan(new NameAndId(((SharedPlayerProfile)((Object)target)).buildGameProfile()), reason, expires, source);
    }

    @Override
    public boolean isBanned(PlayerProfile target) {
        return this.isBanned((SharedPlayerProfile)((Object)target));
    }

    @Override
    public void pardon(PlayerProfile target) {
        this.pardon((SharedPlayerProfile)((Object)target));
    }

    @Override
    public BanEntry<PlayerProfile> addBan(PlayerProfile target, String reason, Instant expires, String source) {
        Date date = expires != null ? Date.from(expires) : null;
        return this.addBan(target, reason, date, source);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(PlayerProfile target, String reason, Duration duration, String source) {
        Instant instant = duration != null ? Instant.now().plus(duration) : null;
        return this.addBan(target, reason, instant, source);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(String target, String reason, Date expires, String source) {
        Preconditions.checkArgument(target != null, "Ban target cannot be null");
        return this.addBan(CraftProfileBanList.getProfileByName(target), reason, expires, source);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(org.bukkit.profile.PlayerProfile target, String reason, Date expires, String source) {
        Preconditions.checkArgument(target != null, "PlayerProfile cannot be null");
        Preconditions.checkArgument(target.getUniqueId() != null, "The PlayerProfile UUID cannot be null");
        return this.addBan(new NameAndId(((SharedPlayerProfile)((Object)target)).buildGameProfile()), reason, expires, source);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(org.bukkit.profile.PlayerProfile target, String reason, Instant expires, String source) {
        Date date = expires != null ? Date.from(expires) : null;
        return this.addBan(target, reason, date, source);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(org.bukkit.profile.PlayerProfile target, String reason, Duration duration, String source) {
        Instant instant = duration != null ? Instant.now().plus(duration) : null;
        return this.addBan(target, reason, instant, source);
    }

    @Override
    public Set<BanEntry> getBanEntries() {
        ImmutableSet.Builder builder = ImmutableSet.builder();
        for (UserBanListEntry entry : this.list.getEntries()) {
            NameAndId profile = (NameAndId)entry.getUser();
            builder.add(new CraftProfileBanEntry(profile, entry, this.list));
        }
        return builder.build();
    }

    @Override
    public Set<BanEntry<PlayerProfile>> getEntries() {
        ImmutableSet.Builder builder = ImmutableSet.builder();
        for (UserBanListEntry entry : this.list.getEntries()) {
            NameAndId profile = (NameAndId)entry.getUser();
            builder.add(new CraftProfileBanEntry(profile, entry, this.list));
        }
        return builder.build();
    }

    @Override
    public boolean isBanned(org.bukkit.profile.PlayerProfile target) {
        return this.isBanned((SharedPlayerProfile)((Object)target));
    }

    @Override
    private boolean isBanned(SharedPlayerProfile target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        return this.isBanned(new NameAndId(target.buildGameProfile()));
    }

    @Override
    public boolean isBanned(String target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        return this.isBanned(CraftProfileBanList.getProfile(target));
    }

    @Override
    public void pardon(org.bukkit.profile.PlayerProfile target) {
        this.pardon((SharedPlayerProfile)((Object)target));
    }

    @Override
    private void pardon(SharedPlayerProfile target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        this.pardon(new NameAndId(target.buildGameProfile()));
    }

    @Override
    public void pardon(String target) {
        Preconditions.checkArgument(target != null, "Target cannot be null");
        this.pardon(CraftProfileBanList.getProfile(target));
    }

    @Override
    public BanEntry<PlayerProfile> getBanEntry(NameAndId profile) {
        if (profile == null) {
            return null;
        }
        UserBanListEntry entry = (UserBanListEntry)this.list.get(profile);
        if (entry == null) {
            return null;
        }
        return new CraftProfileBanEntry(profile, entry, this.list);
    }

    @Override
    public BanEntry<PlayerProfile> addBan(NameAndId profile, String reason, Date expires, String source) {
        if (profile == null) {
            return null;
        }
        UserBanListEntry entry = new UserBanListEntry(profile, new Date(), source == null || source.isBlank() ? null : source, expires, reason == null || reason.isBlank() ? null : reason);
        this.list.add(entry);
        return new CraftProfileBanEntry(profile, entry, this.list);
    }

    @Override
    private void pardon(NameAndId profile) {
        this.list.remove(profile);
    }

    @Override
    private boolean isBanned(NameAndId profile) {
        return profile != null && this.list.isBanned(profile);
    }

    static NameAndId getProfile(String target) {
        UUID uuid = null;
        try {
            uuid = UUID.fromString(target);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        return uuid != null ? CraftProfileBanList.getProfileByUUID(uuid) : CraftProfileBanList.getProfileByName(target);
    }

    static NameAndId getProfileByUUID(UUID uuid) {
        return MinecraftServer.getServer() != null ? (NameAndId)MinecraftServer.getServer().services().nameToIdCache().get(uuid).orElse(null) : null;
    }

    static NameAndId getProfileByName(String name) {
        return MinecraftServer.getServer() != null ? (NameAndId)MinecraftServer.getServer().services().nameToIdCache().get(name).orElse(null) : null;
    }
}

