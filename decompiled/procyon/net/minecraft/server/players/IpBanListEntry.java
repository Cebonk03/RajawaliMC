// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import java.util.Date;

public class IpBanListEntry extends BanListEntry<String>
{
    public IpBanListEntry(final String ip) {
        this(ip, null, null, null, null);
    }
    
    public IpBanListEntry(final String ip, final Date created, final String source, final Date expires, final String reason) {
        super(ip, created, source, expires, reason);
    }
    
    @Override
    public Component getDisplayName() {
        return Component.literal(String.valueOf(((StoredUserEntry<Object>)this).getUser()));
    }
    
    public IpBanListEntry(final JsonObject entryData) {
        super(createIpInfo(entryData), entryData);
    }
    
    private static String createIpInfo(final JsonObject json) {
        return json.has("ip") ? json.get("ip").getAsString() : null;
    }
    
    @Override
    protected void serialize(final JsonObject data) {
        if (this.getUser() != null) {
            data.addProperty("ip", this.getUser());
            super.serialize(data);
        }
    }
}
