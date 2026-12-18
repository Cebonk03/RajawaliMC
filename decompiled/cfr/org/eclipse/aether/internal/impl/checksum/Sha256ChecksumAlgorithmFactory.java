/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.internal.impl.checksum.MessageDigestChecksumAlgorithmFactorySupport;

@Singleton
@Named(value="SHA-256")
public class Sha256ChecksumAlgorithmFactory
extends MessageDigestChecksumAlgorithmFactorySupport {
    public static final String NAME = "SHA-256";
    private static transient /* synthetic */ String fobiEJyfcW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Inject
    public Sha256ChecksumAlgorithmFactory() {
        super(NAME, "sha256");
    }
}

