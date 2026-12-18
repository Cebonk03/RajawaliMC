// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.google.gson.JsonObject;

public abstract class StoredUserEntry<T>
{
    private final T user;
    
    public StoredUserEntry(final T user) {
        this.user = user;
    }
    
    public T getUser() {
        return this.user;
    }
    
    boolean hasExpired() {
        return false;
    }
    
    protected abstract void serialize(final JsonObject p0);
}
