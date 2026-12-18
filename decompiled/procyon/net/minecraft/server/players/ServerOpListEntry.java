// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import net.minecraft.server.permissions.PermissionLevel;
import com.google.gson.JsonObject;
import net.minecraft.server.permissions.LevelBasedPermissionSet;

public class ServerOpListEntry extends StoredUserEntry<NameAndId>
{
    private final LevelBasedPermissionSet permissions;
    private final boolean bypassesPlayerLimit;
    
    public ServerOpListEntry(final NameAndId user, final LevelBasedPermissionSet permissions, final boolean bypassesPlayerLimit) {
        super(user);
        this.permissions = permissions;
        this.bypassesPlayerLimit = bypassesPlayerLimit;
    }
    
    public ServerOpListEntry(final JsonObject user) {
        super(NameAndId.fromJson(user));
        final PermissionLevel permissionLevel = user.has("level") ? PermissionLevel.byId(user.get("level").getAsInt()) : PermissionLevel.ALL;
        this.permissions = LevelBasedPermissionSet.forLevel(permissionLevel);
        this.bypassesPlayerLimit = (user.has("bypassesPlayerLimit") && user.get("bypassesPlayerLimit").getAsBoolean());
    }
    
    public LevelBasedPermissionSet permissions() {
        return this.permissions;
    }
    
    public boolean getBypassesPlayerLimit() {
        return this.bypassesPlayerLimit;
    }
    
    @Override
    protected void serialize(final JsonObject data) {
        if (this.getUser() != null) {
            this.getUser().appendTo(data);
            data.addProperty("level", this.permissions.level().id());
            data.addProperty("bypassesPlayerLimit", this.bypassesPlayerLimit);
        }
    }
}
