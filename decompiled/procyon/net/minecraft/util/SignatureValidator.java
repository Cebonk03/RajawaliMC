// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import com.mojang.authlib.yggdrasil.ServicesKeyInfo;
import java.util.Collection;
import com.mojang.authlib.yggdrasil.ServicesKeyType;
import com.mojang.authlib.yggdrasil.ServicesKeySet;
import java.security.PublicKey;
import java.security.SignatureException;
import java.util.Objects;
import java.security.Signature;
import org.slf4j.Logger;

public interface SignatureValidator
{
    public static final SignatureValidator NO_VALIDATION = (updater, signature) -> true;
    public static final Logger LOGGER = LogUtils.getLogger();
    
    boolean validate(final SignatureUpdater p0, final byte[] p1);
    
    default boolean validate(final byte[] digest, final byte[] signature) {
        return this.validate(output -> output.update(digest), signature);
    }
    
    default boolean verifySignature(final SignatureUpdater updater, final byte[] signatureBytes, final Signature signature) throws SignatureException {
        Objects.requireNonNull(signature);
        updater.update(signature::update);
        return signature.verify(signatureBytes);
    }
    
    default SignatureValidator from(final PublicKey publicKey, final String algorithm) {
        return (updater, signatureBytes) -> {
            try {
                final Signature instance = Signature.getInstance(algorithm);
                instance.initVerify(publicKey);
                return verifySignature(updater, signatureBytes, instance);
            }
            catch (final Exception var5) {
                SignatureValidator.LOGGER.error("Failed to verify signature", var5);
                return false;
            }
        };
    }
    
    default SignatureValidator from(final ServicesKeySet serviceKeySet, final ServicesKeyType serviceKeyType) {
        final Collection<ServicesKeyInfo> collection = serviceKeySet.keys(serviceKeyType);
        return collection.isEmpty() ? null : ((updater, signatureBytes) -> collection.stream().anyMatch(servicesKeyInfo -> {
            final Signature signature = servicesKeyInfo.signature();
            try {
                return verifySignature(updater, signatureBytes, signature);
            }
            catch (final SignatureException var5) {
                SignatureValidator.LOGGER.error("Failed to verify Services signature", var5);
                return false;
            }
        }));
    }
}
