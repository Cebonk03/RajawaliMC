// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.UUID;
import com.google.gson.JsonObject;
import java.util.Date;
import net.minecraft.network.chat.Component;

public class UserBanListEntry extends BanListEntry<NameAndId>
{
    private static final Component MESSAGE_UNKNOWN_USER;
    
    public UserBanListEntry(final NameAndId user) {
        this(user, null, null, null, null);
    }
    
    public UserBanListEntry(final NameAndId user, final Date created, final String source, final Date expires, final String reason) {
        super(user, created, source, expires, reason);
    }
    
    public UserBanListEntry(final JsonObject entryData) {
        super(parseNameAndId(entryData), entryData);
    }
    
    @Override
    protected void serialize(final JsonObject data) {
        if (this.getUser() != null) {
            this.getUser().appendTo(data);
            super.serialize(data);
        }
    }
    
    @Override
    public Component getDisplayName() {
        final NameAndId nameAndId = this.getUser();
        return (nameAndId != null) ? Component.literal(nameAndId.name()) : UserBanListEntry.MESSAGE_UNKNOWN_USER;
    }
    
    private static NameAndId parseNameAndId(final JsonObject json) {
        UUID uuid = null;
        String name = null;
        if (json.has("uuid")) {
            final String asString = json.get("uuid").getAsString();
            try {
                uuid = UUID.fromString(asString);
            }
            catch (final Throwable t) {}
        }
        if (json.has("name")) {
            name = json.get("name").getAsString();
        }
        if (uuid != null || name != null) {
            return new NameAndId(uuid, name);
        }
        return null;
    }
    
    static {
        MESSAGE_UNKNOWN_USER = Component.translatable("commands.banlist.entry.unknown");
    }
}
