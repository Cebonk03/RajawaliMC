/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.checksum;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.internal.impl.checksum.MessageDigestChecksumAlgorithmFactorySupport;

@Singleton
@Named(value="MD5")
public class Md5ChecksumAlgorithmFactory
extends MessageDigestChecksumAlgorithmFactorySupport {
    public static final String NAME = "MD5";
    private static transient /* synthetic */ String eTRUbKgcDz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Inject
    public Md5ChecksumAlgorithmFactory() {
        super(NAME, "md5");
    }
}

