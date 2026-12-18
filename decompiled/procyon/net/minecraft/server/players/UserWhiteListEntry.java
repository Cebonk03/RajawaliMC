// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.google.gson.JsonObject;

public class UserWhiteListEntry extends StoredUserEntry<NameAndId>
{
    public UserWhiteListEntry(final NameAndId user) {
        super(user);
    }
    
    public UserWhiteListEntry(final JsonObject user) {
        super(NameAndId.fromJson(user));
    }
    
    @Override
    protected void serialize(final JsonObject data) {
        if (this.getUser() != null) {
            this.getUser().appendTo(data);
        }
    }
}
