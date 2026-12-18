// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.layout;

import org.eclipse.aether.metadata.Metadata;
import java.net.URI;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.spi.connector.checksum.ChecksumAlgorithmFactory;
import java.util.List;

public interface RepositoryLayout
{
    List<ChecksumAlgorithmFactory> getChecksumAlgorithmFactories();
    
    boolean hasChecksums(final Artifact p0);
    
    URI getLocation(final Artifact p0, final boolean p1);
    
    URI getLocation(final Metadata p0, final boolean p1);
    
    List<RepositoryLayout.ChecksumLocation> getChecksumLocations(final Artifact p0, final boolean p1, final URI p2);
    
    List<RepositoryLayout.ChecksumLocation> getChecksumLocations(final Metadata p0, final boolean p1, final URI p2);
}
