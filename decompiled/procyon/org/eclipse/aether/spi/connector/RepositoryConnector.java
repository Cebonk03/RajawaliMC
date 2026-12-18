// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector;

import java.util.Collection;
import java.io.Closeable;

public interface RepositoryConnector extends Closeable
{
    void get(final Collection<? extends ArtifactDownload> p0, final Collection<? extends MetadataDownload> p1);
    
    void put(final Collection<? extends ArtifactUpload> p0, final Collection<? extends MetadataUpload> p1);
    
    void close();
}
