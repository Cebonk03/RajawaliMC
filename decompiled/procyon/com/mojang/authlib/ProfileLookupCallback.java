// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib;

import java.util.UUID;

public interface ProfileLookupCallback
{
    void onProfileLookupSucceeded(final String p0, final UUID p1);
    
    void onProfileLookupFailed(final String p0, final Exception p1);
}
