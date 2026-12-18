// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named("SHA-512")
public class Sha512ChecksumAlgorithmFactory extends MessageDigestChecksumAlgorithmFactorySupport
{
    public static final String NAME = "SHA-512";
    
    @Inject
    public Sha512ChecksumAlgorithmFactory() {
        super("SHA-512", "sha512");
    }
}
