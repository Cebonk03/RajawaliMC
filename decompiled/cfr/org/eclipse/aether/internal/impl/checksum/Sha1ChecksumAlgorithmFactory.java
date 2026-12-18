/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.internal.impl.checksum.MessageDigestChecksumAlgorithmFactorySupport;

@Singleton
@Named(value="SHA-1")
public class Sha1ChecksumAlgorithmFactory
extends MessageDigestChecksumAlgorithmFactorySupport {
    public static final String NAME = "SHA-1";
    private static transient /* synthetic */ String opAYwFBfjx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Inject
    public Sha1ChecksumAlgorithmFactory() {
        super(NAME, "sha1");
    }
}

