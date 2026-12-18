/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.checksum;

import java.nio.ByteBuffer;

public interface ChecksumAlgorithm {
    public void update(ByteBuffer var1);

    public String checksum();
}

