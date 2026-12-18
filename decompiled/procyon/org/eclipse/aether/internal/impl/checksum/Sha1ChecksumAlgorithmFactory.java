// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named("SHA-1")
public class Sha1ChecksumAlgorithmFactory extends MessageDigestChecksumAlgorithmFactorySupport
{
    public static final String NAME = "SHA-1";
    
    @Inject
    public Sha1ChecksumAlgorithmFactory() {
        super("SHA-1", "sha1");
    }
}
