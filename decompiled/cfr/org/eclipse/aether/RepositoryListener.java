/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether;

import org.eclipse.aether.RepositoryEvent;

public interface RepositoryListener {
    public void artifactDescriptorInvalid(RepositoryEvent var1);

    public void artifactDescriptorMissing(RepositoryEvent var1);

    public void metadataInvalid(RepositoryEvent var1);

    public void artifactResolving(RepositoryEvent var1);

    public void artifactResolved(RepositoryEvent var1);

    public void metadataResolving(RepositoryEvent var1);

    public void metadataResolved(RepositoryEvent var1);

    public void artifactDownloading(RepositoryEvent var1);

    public void artifactDownloaded(RepositoryEvent var1);

    public void metadataDownloading(RepositoryEvent var1);

    public void metadataDownloaded(RepositoryEvent var1);

    public void artifactInstalling(RepositoryEvent var1);

    public void artifactInstalled(RepositoryEvent var1);

    public void metadataInstalling(RepositoryEvent var1);

    public void metadataInstalled(RepositoryEvent var1);

    public void artifactDeploying(RepositoryEvent var1);

    public void artifactDeployed(RepositoryEvent var1);

    public void metadataDeploying(RepositoryEvent var1);

    public void metadataDeployed(RepositoryEvent var1);
}

