/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.checksum;

import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithm;

public interface ChecksumAlgorithmFactory {
    public String getName();

    public String getFileExtension();

    public ChecksumAlgorithm getAlgorithm();
}

