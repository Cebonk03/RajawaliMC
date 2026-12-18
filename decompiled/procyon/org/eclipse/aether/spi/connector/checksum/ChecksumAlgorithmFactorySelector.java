// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

import java.util.List;
import java.util.Collection;

public interface ChecksumAlgorithmFactorySelector
{
    ChecksumAlgorithmFactory select(final String p0);
    
    List<ChecksumAlgorithmFactory> selectList(final Collection<String> p0);
    
    Collection<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories();
    
    boolean isChecksumExtension(final String p0);
}
