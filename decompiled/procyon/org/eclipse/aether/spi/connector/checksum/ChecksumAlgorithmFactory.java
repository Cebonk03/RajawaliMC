// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

public interface ChecksumAlgorithmFactory
{
    String getName();
    
    String getFileExtension();
    
    ChecksumAlgorithm getAlgorithm();
}
