// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import com.mojang.authlib.properties.Property;
import java.security.Signature;

public interface ServicesKeyInfo
{
    int keyBitCount();
    
    default int signatureBitCount() {
        return this.keyBitCount();
    }
    
    Signature signature();
    
    boolean validateProperty(final Property p0);
}
