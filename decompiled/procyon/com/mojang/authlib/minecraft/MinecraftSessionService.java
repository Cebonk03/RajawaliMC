// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.minecraft;

import com.mojang.authlib.properties.Property;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.yggdrasil.ProfileResult;
import javax.annotation.Nullable;
import java.net.InetAddress;
import com.mojang.authlib.exceptions.AuthenticationException;
import java.util.UUID;

public interface MinecraftSessionService
{
    void joinServer(final UUID p0, final String p1, final String p2) throws AuthenticationException;
    
    @Nullable
    ProfileResult hasJoinedServer(final String p0, final String p1, @Nullable final InetAddress p2) throws AuthenticationUnavailableException;
    
    @Nullable
    Property getPackedTextures(final GameProfile p0);
    
    MinecraftProfileTextures unpackTextures(final Property p0);
    
    default MinecraftProfileTextures getTextures(final GameProfile profile) {
        final Property packed = this.getPackedTextures(profile);
        return (packed != null) ? this.unpackTextures(packed) : MinecraftProfileTextures.EMPTY;
    }
    
    @Nullable
    ProfileResult fetchProfile(final UUID p0, final boolean p1);
    
    String getSecurePropertyValue(final Property p0) throws InsecurePublicKeyException;
}
