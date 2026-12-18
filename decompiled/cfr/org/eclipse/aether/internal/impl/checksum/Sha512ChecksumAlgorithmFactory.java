/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.internal.impl.checksum.MessageDigestChecksumAlgorithmFactorySupport;

@Singleton
@Named(value="SHA-512")
public class Sha512ChecksumAlgorithmFactory
extends MessageDigestChecksumAlgorithmFactorySupport {
    public static final String NAME = "SHA-512";
    private static transient /* synthetic */ String vrUyRDTqwF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Inject
    public Sha512ChecksumAlgorithmFactory() {
        super(NAME, "sha512");
    }
}

