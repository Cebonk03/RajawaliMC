// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.ban;

import net.minecraft.server.players.StoredUserList;
import net.minecraft.server.MinecraftServer;
import java.util.UUID;
import java.util.Iterator;
import net.minecraft.server.players.UserBanListEntry;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.time.temporal.TemporalAmount;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import net.minecraft.server.players.NameAndId;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import com.google.common.base.Preconditions;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.BanEntry;
import net.minecraft.server.players.UserBanList;
import org.bukkit.ban.ProfileBanList;

public class CraftProfileBanList implements ProfileBanList
{
    private final UserBanList list;
    
    public CraftProfileBanList(final UserBanList list) {
        this.list = list;
    }
    
    @Override
    public BanEntry<PlayerProfile> getBanEntry(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        return this.getBanEntry(getProfile(target));
    }
    
    @Override
    public BanEntry<PlayerProfile> getBanEntry(final org.bukkit.profile.PlayerProfile target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        return this.getBanEntry(new NameAndId(((SharedPlayerProfile)target).buildGameProfile()));
    }
    
    @Override
    public BanEntry<PlayerProfile> getBanEntry(final PlayerProfile target) {
        Preconditions.checkArgument(target != null, (Object)"target cannot be null");
        return this.getBanEntry(new NameAndId(((SharedPlayerProfile)target).buildGameProfile()));
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final PlayerProfile target, final String reason, final Date expires, final String source) {
        Preconditions.checkArgument(target != null, (Object)"PlayerProfile cannot be null");
        Preconditions.checkArgument(target.getId() != null, (Object)"The PlayerProfile UUID cannot be null");
        return this.addBan(new NameAndId(((SharedPlayerProfile)target).buildGameProfile()), reason, expires, source);
    }
    
    @Override
    public boolean isBanned(final PlayerProfile target) {
        return this.isBanned((SharedPlayerProfile)target);
    }
    
    @Override
    public void pardon(final PlayerProfile target) {
        this.pardon((SharedPlayerProfile)target);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final PlayerProfile target, final String reason, final Instant expires, final String source) {
        final Date date = (expires != null) ? Date.from(expires) : null;
        return this.addBan(target, reason, date, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final PlayerProfile target, final String reason, final Duration duration, final String source) {
        final Instant instant = (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null;
        return this.addBan(target, reason, instant, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final String target, final String reason, final Date expires, final String source) {
        Preconditions.checkArgument(target != null, (Object)"Ban target cannot be null");
        return this.addBan(getProfileByName(target), reason, expires, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final org.bukkit.profile.PlayerProfile target, final String reason, final Date expires, final String source) {
        Preconditions.checkArgument(target != null, (Object)"PlayerProfile cannot be null");
        Preconditions.checkArgument(target.getUniqueId() != null, (Object)"The PlayerProfile UUID cannot be null");
        return this.addBan(new NameAndId(((SharedPlayerProfile)target).buildGameProfile()), reason, expires, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final org.bukkit.profile.PlayerProfile target, final String reason, final Instant expires, final String source) {
        final Date date = (expires != null) ? Date.from(expires) : null;
        return this.addBan(target, reason, date, source);
    }
    
    @Override
    public BanEntry<PlayerProfile> addBan(final org.bukkit.profile.PlayerProfile target, final String reason, final Duration duration, final String source) {
        final Instant instant = (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null;
        return this.addBan(target, reason, instant, source);
    }
    
    @Override
    public Set<BanEntry> getBanEntries() {
        final ImmutableSet.Builder<BanEntry> builder = (ImmutableSet.Builder<BanEntry>)ImmutableSet.builder();
        for (final UserBanListEntry entry : ((StoredUserList<K, UserBanListEntry>)this.list).getEntries()) {
            final NameAndId profile = entry.getUser();
            builder.add(new CraftProfileBanEntry(profile, entry, this.list));
        }
        return builder.build();
    }
    
    @Override
    public Set<BanEntry<PlayerProfile>> getEntries() {
        final ImmutableSet.Builder<BanEntry<PlayerProfile>> builder = ImmutableSet.builder();
        for (final UserBanListEntry entry : ((StoredUserList<K, UserBanListEntry>)this.list).getEntries()) {
            final NameAndId profile = entry.getUser();
            builder.add(new CraftProfileBanEntry(profile, entry, this.list));
        }
        return builder.build();
    }
    
    @Override
    public boolean isBanned(final org.bukkit.profile.PlayerProfile target) {
        return this.isBanned((SharedPlayerProfile)target);
    }
    
    private boolean isBanned(final SharedPlayerProfile target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        return this.isBanned(new NameAndId(target.buildGameProfile()));
    }
    
    @Override
    public boolean isBanned(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        return this.isBanned(getProfile(target));
    }
    
    @Override
    public void pardon(final org.bukkit.profile.PlayerProfile target) {
        this.pardon((SharedPlayerProfile)target);
    }
    
    private void pardon(final SharedPlayerProfile target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        this.pardon(new NameAndId(target.buildGameProfile()));
    }
    
    @Override
    public void pardon(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        this.pardon(getProfile(target));
    }
    
    public BanEntry<PlayerProfile> getBanEntry(final NameAndId profile) {
        if (profile == null) {
            return null;
        }
        final UserBanListEntry entry = this.list.get(profile);
        if (entry == null) {
            return null;
        }
        return new CraftProfileBanEntry(profile, entry, this.list);
    }
    
    public BanEntry<PlayerProfile> addBan(final NameAndId profile, final String reason, final Date expires, final String source) {
        if (profile == null) {
            return null;
        }
        final UserBanListEntry entry = new UserBanListEntry(profile, new Date(), (source == null || source.isBlank()) ? null : source, expires, (reason == null || reason.isBlank()) ? null : reason);
        this.list.add(entry);
        return new CraftProfileBanEntry(profile, entry, this.list);
    }
    
    private void pardon(final NameAndId profile) {
        this.list.remove(profile);
    }
    
    private boolean isBanned(final NameAndId profile) {
        return profile != null && this.list.isBanned(profile);
    }
    
    static NameAndId getProfile(final String target) {
        UUID uuid = null;
        try {
            uuid = UUID.fromString(target);
        }
        catch (final IllegalArgumentException ex) {}
        return (uuid != null) ? getProfileByUUID(uuid) : getProfileByName(target);
    }
    
    static NameAndId getProfileByUUID(final UUID uuid) {
        return (MinecraftServer.getServer() != null) ? MinecraftServer.getServer().services().nameToIdCache().get(uuid).orElse(null) : null;
    }
    
    static NameAndId getProfileByName(final String name) {
        return (MinecraftServer.getServer() != null) ? MinecraftServer.getServer().services().nameToIdCache().get(name).orElse(null) : null;
    }
}
