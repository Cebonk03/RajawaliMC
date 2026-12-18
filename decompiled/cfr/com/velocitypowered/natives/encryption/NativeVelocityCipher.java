/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.velocitypowered.natives.encryption.OpenSslCipherImpl
 *  com.velocitypowered.natives.util.BufferPreference
 */
package com.velocitypowered.natives.encryption;

import com.google.common.base.Preconditions;
import com.velocitypowered.natives.encryption.OpenSslCipherImpl;
import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipherFactory;
import com.velocitypowered.natives.util.BufferPreference;
import io.netty.buffer.ByteBuf;
import java.security.GeneralSecurityException;
import javax.crypto.SecretKey;

public class NativeVelocityCipher
implements VelocityCipher {
    public static final VelocityCipherFactory FACTORY = new VelocityCipherFactory(){
        private static transient /* synthetic */ String FQIQERCaIJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public VelocityCipher forEncryption(SecretKey key) throws GeneralSecurityException {
            return new NativeVelocityCipher(true, key);
        }

        @Override
        public VelocityCipher forDecryption(SecretKey key) throws GeneralSecurityException {
            return new NativeVelocityCipher(false, key);
        }
    };
    private final long ctx;
    private boolean disposed = false;
    private static transient /* synthetic */ String tcgvyRSCvG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NativeVelocityCipher(boolean encrypt, SecretKey key) throws GeneralSecurityException {
        this.ctx = OpenSslCipherImpl.init((byte[])key.getEncoded(), (boolean)encrypt);
    }

    @Override
    public void process(ByteBuf source) {
        this.ensureNotDisposed();
        long base = source.memoryAddress() + (long)source.readerIndex();
        int len = source.readableBytes();
        OpenSslCipherImpl.process((long)this.ctx, (long)base, (int)len, (long)base);
    }

    @Override
    public void close() {
        if (!this.disposed) {
            OpenSslCipherImpl.free((long)this.ctx);
        }
        this.disposed = true;
    }

    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, "Object already disposed");
    }

    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.DIRECT_REQUIRED;
    }
}

