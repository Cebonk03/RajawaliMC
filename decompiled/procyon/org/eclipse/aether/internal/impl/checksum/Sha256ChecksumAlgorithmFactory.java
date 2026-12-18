// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named("SHA-256")
public class Sha256ChecksumAlgorithmFactory extends MessageDigestChecksumAlgorithmFactorySupport
{
    public static final String NAME = "SHA-256";
    
    @Inject
    public Sha256ChecksumAlgorithmFactory() {
        super("SHA-256", "sha256");
    }
}
