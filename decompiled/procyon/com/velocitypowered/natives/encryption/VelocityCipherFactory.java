// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.encryption;

import java.security.GeneralSecurityException;
import javax.crypto.SecretKey;

public interface VelocityCipherFactory
{
    VelocityCipher forEncryption(final SecretKey p0) throws GeneralSecurityException;
    
    VelocityCipher forDecryption(final SecretKey p0) throws GeneralSecurityException;
}
