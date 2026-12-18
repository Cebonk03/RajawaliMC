// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.security.SignatureException;

@FunctionalInterface
public interface SignatureUpdater
{
    void update(final Output p0) throws SignatureException;
    
    @FunctionalInterface
    public interface Output
    {
        void update(final byte[] p0) throws SignatureException;
    }
}
