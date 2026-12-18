// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib;

import com.mojang.authlib.yggdrasil.response.NameAndId;
import java.util.Optional;

public interface GameProfileRepository
{
    void findProfilesByNames(final String[] p0, final ProfileLookupCallback p1);
    
    Optional<NameAndId> findProfileByName(final String p0);
}
