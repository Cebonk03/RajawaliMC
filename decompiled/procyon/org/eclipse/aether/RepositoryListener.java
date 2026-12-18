// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

public interface RepositoryListener
{
    void artifactDescriptorInvalid(final RepositoryEvent p0);
    
    void artifactDescriptorMissing(final RepositoryEvent p0);
    
    void metadataInvalid(final RepositoryEvent p0);
    
    void artifactResolving(final RepositoryEvent p0);
    
    void artifactResolved(final RepositoryEvent p0);
    
    void metadataResolving(final RepositoryEvent p0);
    
    void metadataResolved(final RepositoryEvent p0);
    
    void artifactDownloading(final RepositoryEvent p0);
    
    void artifactDownloaded(final RepositoryEvent p0);
    
    void metadataDownloading(final RepositoryEvent p0);
    
    void metadataDownloaded(final RepositoryEvent p0);
    
    void artifactInstalling(final RepositoryEvent p0);
    
    void artifactInstalled(final RepositoryEvent p0);
    
    void metadataInstalling(final RepositoryEvent p0);
    
    void metadataInstalled(final RepositoryEvent p0);
    
    void artifactDeploying(final RepositoryEvent p0);
    
    void artifactDeployed(final RepositoryEvent p0);
    
    void metadataDeploying(final RepositoryEvent p0);
    
    void metadataDeployed(final RepositoryEvent p0);
}
