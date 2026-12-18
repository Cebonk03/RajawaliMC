// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.encryption;

import com.velocitypowered.natives.util.BufferPreference;
import com.google.common.base.Preconditions;
import io.netty.buffer.ByteBuf;
import java.security.GeneralSecurityException;
import javax.crypto.SecretKey;

public class NativeVelocityCipher implements VelocityCipher
{
    public static final VelocityCipherFactory FACTORY;
    private final long ctx;
    private boolean disposed;
    
    private NativeVelocityCipher(final boolean encrypt, final SecretKey key) throws GeneralSecurityException {
        this.disposed = false;
        this.ctx = OpenSslCipherImpl.init(key.getEncoded(), encrypt);
    }
    
    @Override
    public void process(final ByteBuf source) {
        this.ensureNotDisposed();
        final long base = source.memoryAddress() + source.readerIndex();
        final int len = source.readableBytes();
        OpenSslCipherImpl.process(this.ctx, base, len, base);
    }
    
    @Override
    public void close() {
        if (!this.disposed) {
            OpenSslCipherImpl.free(this.ctx);
        }
        this.disposed = true;
    }
    
    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, (Object)"Object already disposed");
    }
    
    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.DIRECT_REQUIRED;
    }
    
    static {
        FACTORY = new VelocityCipherFactory() {
            @Override
            public VelocityCipher forEncryption(final SecretKey key) throws GeneralSecurityException {
                return new NativeVelocityCipher(true, key);
            }
            
            @Override
            public VelocityCipher forDecryption(final SecretKey key) throws GeneralSecurityException {
                return new NativeVelocityCipher(false, key);
            }
        };
    }
}
