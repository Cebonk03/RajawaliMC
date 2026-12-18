// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.deployment.DeploymentException;
import org.eclipse.aether.deployment.DeployResult;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.installation.InstallationException;
import org.eclipse.aether.installation.InstallResult;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.resolution.MetadataResult;
import org.eclipse.aether.resolution.MetadataRequest;
import java.util.List;
import java.util.Collection;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.resolution.VersionRangeRequest;

public interface RepositorySystem
{
    VersionRangeResult resolveVersionRange(final RepositorySystemSession p0, final VersionRangeRequest p1) throws VersionRangeResolutionException;
    
    VersionResult resolveVersion(final RepositorySystemSession p0, final VersionRequest p1) throws VersionResolutionException;
    
    ArtifactDescriptorResult readArtifactDescriptor(final RepositorySystemSession p0, final ArtifactDescriptorRequest p1) throws ArtifactDescriptorException;
    
    CollectResult collectDependencies(final RepositorySystemSession p0, final CollectRequest p1) throws DependencyCollectionException;
    
    DependencyResult resolveDependencies(final RepositorySystemSession p0, final DependencyRequest p1) throws DependencyResolutionException;
    
    ArtifactResult resolveArtifact(final RepositorySystemSession p0, final ArtifactRequest p1) throws ArtifactResolutionException;
    
    List<ArtifactResult> resolveArtifacts(final RepositorySystemSession p0, final Collection<? extends ArtifactRequest> p1) throws ArtifactResolutionException;
    
    List<MetadataResult> resolveMetadata(final RepositorySystemSession p0, final Collection<? extends MetadataRequest> p1);
    
    InstallResult install(final RepositorySystemSession p0, final InstallRequest p1) throws InstallationException;
    
    DeployResult deploy(final RepositorySystemSession p0, final DeployRequest p1) throws DeploymentException;
    
    LocalRepositoryManager newLocalRepositoryManager(final RepositorySystemSession p0, final LocalRepository p1);
    
    SyncContext newSyncContext(final RepositorySystemSession p0, final boolean p1);
    
    List<RemoteRepository> newResolutionRepositories(final RepositorySystemSession p0, final List<RemoteRepository> p1);
    
    RemoteRepository newDeploymentRepository(final RepositorySystemSession p0, final RemoteRepository p1);
    
    void addOnSystemEndedHandler(final Runnable p0);
    
    void shutdown();
}
