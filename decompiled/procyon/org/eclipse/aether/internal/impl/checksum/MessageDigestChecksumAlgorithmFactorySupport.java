// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.checksum;

import java.security.NoSuchAlgorithmException;
import java.security.MessageDigest;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithm;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactorySupport;

public abstract class MessageDigestChecksumAlgorithmFactorySupport extends ChecksumAlgorithmFactorySupport
{
    public MessageDigestChecksumAlgorithmFactorySupport(final String name, final String extension) {
        super(name, extension);
    }
    
    @Override
    public ChecksumAlgorithm getAlgorithm() {
        try {
            final MessageDigest messageDigest = MessageDigest.getInstance(this.getName());
            return (ChecksumAlgorithm)new MessageDigestChecksumAlgorithmFactorySupport.MessageDigestChecksumAlgorithmFactorySupport$1(this, messageDigest);
        }
        catch (final NoSuchAlgorithmException e) {
            throw new IllegalStateException("MessageDigest algorithm " + this.getName() + " not supported, but is required by resolver.", e);
        }
    }
}
