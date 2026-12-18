/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether;

import java.util.Map;
import org.eclipse.aether.RepositoryCache;
import org.eclipse.aether.RepositoryListener;
import org.eclipse.aether.SessionData;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.repository.AuthenticationSelector;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.MirrorSelector;
import org.eclipse.aether.repository.ProxySelector;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicy;
import org.eclipse.aether.resolution.ResolutionErrorPolicy;
import org.eclipse.aether.transfer.TransferListener;
import org.eclipse.aether.transform.FileTransformerManager;

public interface RepositorySystemSession {
    public boolean isOffline();

    public boolean isIgnoreArtifactDescriptorRepositories();

    public ResolutionErrorPolicy getResolutionErrorPolicy();

    public ArtifactDescriptorPolicy getArtifactDescriptorPolicy();

    public String getChecksumPolicy();

    public String getUpdatePolicy();

    public LocalRepository getLocalRepository();

    public LocalRepositoryManager getLocalRepositoryManager();

    public WorkspaceReader getWorkspaceReader();

    public RepositoryListener getRepositoryListener();

    public TransferListener getTransferListener();

    public Map<String, String> getSystemProperties();

    public Map<String, String> getUserProperties();

    public Map<String, Object> getConfigProperties();

    public MirrorSelector getMirrorSelector();

    public ProxySelector getProxySelector();

    public AuthenticationSelector getAuthenticationSelector();

    public ArtifactTypeRegistry getArtifactTypeRegistry();

    public DependencyTraverser getDependencyTraverser();

    public DependencyManager getDependencyManager();

    public DependencySelector getDependencySelector();

    public VersionFilter getVersionFilter();

    public DependencyGraphTransformer getDependencyGraphTransformer();

    public SessionData getData();

    public RepositoryCache getCache();

    @Deprecated
    public FileTransformerManager getFileTransformerManager();
}

