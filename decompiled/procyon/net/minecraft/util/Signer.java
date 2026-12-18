// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.security.SignatureException;
import java.util.Objects;
import java.security.Signature;
import java.security.PrivateKey;
import org.slf4j.Logger;

public interface Signer
{
    public static final Logger LOGGER = LogUtils.getLogger();
    
    byte[] sign(final SignatureUpdater p0);
    
    default byte[] sign(final byte[] signature) {
        return this.sign(output -> output.update(signature));
    }
    
    default Signer from(final PrivateKey privateKey, final String algorithm) {
        return updater -> {
            try {
                final Signature instance = Signature.getInstance(algorithm);
                instance.initSign(privateKey);
                final Object obj;
                Objects.requireNonNull(obj);
                updater.update(obj::update);
                return instance.sign();
            }
            catch (final Exception var4) {
                throw new IllegalStateException("Failed to sign message", var4);
            }
        };
    }
}
