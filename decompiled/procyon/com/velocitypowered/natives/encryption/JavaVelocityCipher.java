// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.encryption;

import com.velocitypowered.natives.util.BufferPreference;
import javax.crypto.ShortBufferException;
import com.google.common.base.Preconditions;
import io.netty.buffer.ByteBuf;
import java.security.GeneralSecurityException;
import java.security.spec.AlgorithmParameterSpec;
import java.security.Key;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.SecretKey;
import javax.crypto.Cipher;

public class JavaVelocityCipher implements VelocityCipher
{
    public static final VelocityCipherFactory FACTORY;
    private final Cipher cipher;
    private boolean disposed;
    
    private JavaVelocityCipher(final boolean encrypt, final SecretKey key) throws GeneralSecurityException {
        this.disposed = false;
        (this.cipher = Cipher.getInstance("AES/CFB8/NoPadding")).init(encrypt ? 1 : 2, key, new IvParameterSpec(key.getEncoded()));
    }
    
    @Override
    public void process(final ByteBuf source) {
        this.ensureNotDisposed();
        Preconditions.checkArgument(source.hasArray(), (Object)"No source array");
        final int inBytes = source.readableBytes();
        final int baseOffset = source.arrayOffset() + source.readerIndex();
        try {
            this.cipher.update(source.array(), baseOffset, inBytes, source.array(), baseOffset);
        }
        catch (final ShortBufferException ex) {
            throw new AssertionError((Object)"Cipher update did not operate in place and requested a larger buffer than the source buffer");
        }
    }
    
    @Override
    public void close() {
        this.disposed = true;
    }
    
    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, (Object)"Object already disposed");
    }
    
    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.HEAP_REQUIRED;
    }
    
    static {
        FACTORY = new VelocityCipherFactory() {
            @Override
            public VelocityCipher forEncryption(final SecretKey key) throws GeneralSecurityException {
                return new JavaVelocityCipher(true, key);
            }
            
            @Override
            public VelocityCipher forDecryption(final SecretKey key) throws GeneralSecurityException {
                return new JavaVelocityCipher(false, key);
            }
        };
    }
}
