// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

import java.nio.ByteBuffer;

public interface ChecksumAlgorithm
{
    void update(final ByteBuffer p0);
    
    String checksum();
}
