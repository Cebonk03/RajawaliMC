// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.ban;

import java.time.Instant;
import com.google.common.net.InetAddresses;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.IpBanList;
import java.util.Date;
import java.net.InetAddress;
import org.bukkit.BanEntry;

public final class CraftIpBanEntry implements BanEntry<InetAddress>
{
    private static final Date minorDate;
    private final IpBanList list;
    private final String target;
    private Date created;
    private String source;
    private Date expiration;
    private String reason;
    
    public CraftIpBanEntry(final String target, final IpBanListEntry entry, final IpBanList list) {
        this.list = list;
        this.target = target;
        this.created = ((entry.getCreated() != null) ? new Date(entry.getCreated().getTime()) : null);
        this.source = entry.getSource();
        this.expiration = ((entry.getExpires() != null) ? new Date(entry.getExpires().getTime()) : null);
        this.reason = entry.getReason();
    }
    
    @Override
    public String getTarget() {
        return this.target;
    }
    
    @Override
    public InetAddress getBanTarget() {
        return InetAddresses.forString(this.target);
    }
    
    @Override
    public Date getCreated() {
        return (this.created == null) ? null : ((Date)this.created.clone());
    }
    
    @Override
    public void setCreated(final Date created) {
        this.created = created;
    }
    
    @Override
    public String getSource() {
        return this.source;
    }
    
    @Override
    public void setSource(final String source) {
        this.source = source;
    }
    
    @Override
    public Date getExpiration() {
        return (this.expiration == null) ? null : ((Date)this.expiration.clone());
    }
    
    @Override
    public void setExpiration(Date expiration) {
        if (expiration != null && expiration.getTime() == CraftIpBanEntry.minorDate.getTime()) {
            expiration = null;
        }
        this.expiration = expiration;
    }
    
    @Override
    public String getReason() {
        return this.reason;
    }
    
    @Override
    public void setReason(final String reason) {
        this.reason = reason;
    }
    
    @Override
    public void save() {
        final IpBanListEntry entry = new IpBanListEntry(this.target, this.created, this.source, this.expiration, this.reason);
        this.list.add(entry);
    }
    
    @Override
    public void remove() {
        this.list.remove(this.target);
    }
    
    static {
        minorDate = Date.from(Instant.parse("1899-12-31T04:00:00Z"));
    }
}
