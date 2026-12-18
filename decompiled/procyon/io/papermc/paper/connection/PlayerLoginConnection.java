// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import com.destroystokyo.paper.profile.PlayerProfile;

public interface PlayerLoginConnection extends ReadablePlayerCookieConnection
{
    PlayerProfile getAuthenticatedProfile();
    
    PlayerProfile getUnsafeProfile();
}
