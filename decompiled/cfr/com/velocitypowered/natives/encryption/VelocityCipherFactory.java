/*
 * Decompiled with CFR 0.152.
 */
package com.velocitypowered.natives.encryption;

import com.velocitypowered.natives.encryption.VelocityCipher;
import java.security.GeneralSecurityException;
import javax.crypto.SecretKey;

public interface VelocityCipherFactory {
    public VelocityCipher forEncryption(SecretKey var1) throws GeneralSecurityException;

    public VelocityCipher forDecryption(SecretKey var1) throws GeneralSecurityException;
}

