// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.Optional;

public interface UserNameToIdResolver
{
    void add(final NameAndId p0);
    
    Optional<NameAndId> get(final String p0);
    
    Optional<NameAndId> get(final UUID p0);
    
    void resolveOfflineUsers(final boolean p0);
    
    void save();
    
    void save(final boolean p0);
    
    @Nullable
    NameAndId getIfCached(final String p0);
}
