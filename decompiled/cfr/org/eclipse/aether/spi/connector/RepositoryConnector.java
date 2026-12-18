/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector;

import java.io.Closeable;
import java.util.Collection;
import org.eclipse.aether.spi.connector.ArtifactDownload;
import org.eclipse.aether.spi.connector.ArtifactUpload;
import org.eclipse.aether.spi.connector.MetadataDownload;
import org.eclipse.aether.spi.connector.MetadataUpload;

public interface RepositoryConnector
extends Closeable {
    public void get(Collection<? extends ArtifactDownload> var1, Collection<? extends MetadataDownload> var2);

    public void put(Collection<? extends ArtifactUpload> var1, Collection<? extends MetadataUpload> var2);

    @Override
    public void close();
}

