// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.ban;

import com.google.common.net.InetAddresses;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.time.temporal.TemporalAmount;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import net.minecraft.server.players.IpBanListEntry;
import com.google.common.base.Preconditions;
import java.net.InetAddress;
import org.bukkit.BanEntry;
import org.bukkit.ban.IpBanList;

public class CraftIpBanList implements IpBanList
{
    private final net.minecraft.server.players.IpBanList list;
    
    public CraftIpBanList(final net.minecraft.server.players.IpBanList list) {
        this.list = list;
    }
    
    @Override
    public BanEntry<InetAddress> getBanEntry(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        final IpBanListEntry entry = this.list.get(target);
        if (entry == null) {
            return null;
        }
        return new CraftIpBanEntry(target, entry, this.list);
    }
    
    @Override
    public BanEntry<InetAddress> getBanEntry(final InetAddress target) {
        return this.getBanEntry(this.getIpFromAddress(target));
    }
    
    @Override
    public BanEntry<InetAddress> addBan(final String target, final String reason, final Date expires, final String source) {
        Preconditions.checkArgument(target != null, (Object)"Ban target cannot be null");
        final IpBanListEntry entry = new IpBanListEntry(target, new Date(), (source == null || source.isBlank()) ? null : source, expires, (reason == null || reason.isBlank()) ? null : reason);
        this.list.add(entry);
        return new CraftIpBanEntry(target, entry, this.list);
    }
    
    @Override
    public BanEntry<InetAddress> addBan(final InetAddress target, final String reason, final Date expires, final String source) {
        return this.addBan(this.getIpFromAddress(target), reason, expires, source);
    }
    
    @Override
    public BanEntry<InetAddress> addBan(final InetAddress target, final String reason, final Instant expires, final String source) {
        final Date date = (expires != null) ? Date.from(expires) : null;
        return this.addBan(target, reason, date, source);
    }
    
    @Override
    public BanEntry<InetAddress> addBan(final InetAddress target, final String reason, final Duration duration, final String source) {
        final Instant instant = (duration != null) ? Instant.now().plus((TemporalAmount)duration) : null;
        return this.addBan(target, reason, instant, source);
    }
    
    @Override
    public Set<BanEntry> getBanEntries() {
        final ImmutableSet.Builder<BanEntry> builder = (ImmutableSet.Builder<BanEntry>)ImmutableSet.builder();
        for (final String target : this.list.getUserList()) {
            final IpBanListEntry ipBanEntry = this.list.get(target);
            if (ipBanEntry != null) {
                builder.add(new CraftIpBanEntry(target, ipBanEntry, this.list));
            }
        }
        return builder.build();
    }
    
    @Override
    public Set<BanEntry<InetAddress>> getEntries() {
        final ImmutableSet.Builder<BanEntry<InetAddress>> builder = ImmutableSet.builder();
        for (final String target : this.list.getUserList()) {
            final IpBanListEntry ipBanEntry = this.list.get(target);
            if (ipBanEntry != null) {
                builder.add(new CraftIpBanEntry(target, ipBanEntry, this.list));
            }
        }
        return builder.build();
    }
    
    @Override
    public boolean isBanned(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        return this.list.isBanned(target);
    }
    
    @Override
    public boolean isBanned(final InetAddress target) {
        return this.isBanned(this.getIpFromAddress(target));
    }
    
    @Override
    public void pardon(final String target) {
        Preconditions.checkArgument(target != null, (Object)"Target cannot be null");
        this.list.remove(target);
    }
    
    @Override
    public void pardon(final InetAddress target) {
        this.pardon(this.getIpFromAddress(target));
    }
    
    private String getIpFromAddress(final InetAddress address) {
        if (address == null) {
            return null;
        }
        return InetAddresses.toAddrString(address);
    }
}
