// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.ban;

import java.time.Instant;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;
import java.util.Date;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.BanEntry;

public final class CraftProfileBanEntry implements BanEntry<PlayerProfile>
{
    private static final Date minorDate;
    private final UserBanList list;
    private final NameAndId profile;
    private Date created;
    private String source;
    private Date expiration;
    private String reason;
    
    public CraftProfileBanEntry(final NameAndId profile, final UserBanListEntry entry, final UserBanList list) {
        this.list = list;
        this.profile = profile;
        this.created = ((entry.getCreated() != null) ? new Date(entry.getCreated().getTime()) : null);
        this.source = entry.getSource();
        this.expiration = ((entry.getExpires() != null) ? new Date(entry.getExpires().getTime()) : null);
        this.reason = entry.getReason();
    }
    
    @Override
    public String getTarget() {
        return this.profile.name();
    }
    
    @Override
    public PlayerProfile getBanTarget() {
        return new CraftPlayerProfile(this.profile);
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
        if (expiration != null && expiration.getTime() == CraftProfileBanEntry.minorDate.getTime()) {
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
        final UserBanListEntry entry = new UserBanListEntry(this.profile, this.created, this.source, this.expiration, this.reason);
        this.list.add(entry);
    }
    
    @Override
    public void remove() {
        this.list.remove(this.profile);
    }
    
    static {
        minorDate = Date.from(Instant.parse("1899-12-31T04:00:00Z"));
    }
}
