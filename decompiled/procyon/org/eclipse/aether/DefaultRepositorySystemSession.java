// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

import org.eclipse.aether.transform.FileTransformer;
import java.util.Collection;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.ArtifactType;
import org.eclipse.aether.repository.Authentication;
import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.Iterator;
import org.eclipse.aether.repository.LocalRepository;
import java.util.Objects;
import java.util.Collections;
import java.util.HashMap;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;
import org.eclipse.aether.repository.AuthenticationSelector;
import org.eclipse.aether.repository.ProxySelector;
import org.eclipse.aether.repository.MirrorSelector;
import java.util.Map;
import org.eclipse.aether.transfer.TransferListener;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.transform.FileTransformerManager;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicy;
import org.eclipse.aether.resolution.ResolutionErrorPolicy;

public final class DefaultRepositorySystemSession implements RepositorySystemSession
{
    private boolean readOnly;
    private boolean offline;
    private boolean ignoreArtifactDescriptorRepositories;
    private ResolutionErrorPolicy resolutionErrorPolicy;
    private ArtifactDescriptorPolicy artifactDescriptorPolicy;
    private String checksumPolicy;
    private String updatePolicy;
    private LocalRepositoryManager localRepositoryManager;
    private FileTransformerManager fileTransformerManager;
    private WorkspaceReader workspaceReader;
    private RepositoryListener repositoryListener;
    private TransferListener transferListener;
    private Map<String, String> systemProperties;
    private Map<String, String> systemPropertiesView;
    private Map<String, String> userProperties;
    private Map<String, String> userPropertiesView;
    private Map<String, Object> configProperties;
    private Map<String, Object> configPropertiesView;
    private MirrorSelector mirrorSelector;
    private ProxySelector proxySelector;
    private AuthenticationSelector authenticationSelector;
    private ArtifactTypeRegistry artifactTypeRegistry;
    private DependencyTraverser dependencyTraverser;
    private DependencyManager dependencyManager;
    private DependencySelector dependencySelector;
    private VersionFilter versionFilter;
    private DependencyGraphTransformer dependencyGraphTransformer;
    private SessionData data;
    private RepositoryCache cache;
    
    public DefaultRepositorySystemSession() {
        this.systemProperties = new HashMap<String, String>();
        this.systemPropertiesView = Collections.unmodifiableMap((Map<? extends String, ? extends String>)this.systemProperties);
        this.userProperties = new HashMap<String, String>();
        this.userPropertiesView = Collections.unmodifiableMap((Map<? extends String, ? extends String>)this.userProperties);
        this.configProperties = new HashMap<String, Object>();
        this.configPropertiesView = Collections.unmodifiableMap((Map<? extends String, ?>)this.configProperties);
        this.mirrorSelector = NullMirrorSelector.INSTANCE;
        this.proxySelector = NullProxySelector.INSTANCE;
        this.authenticationSelector = NullAuthenticationSelector.INSTANCE;
        this.artifactTypeRegistry = NullArtifactTypeRegistry.INSTANCE;
        this.fileTransformerManager = NullFileTransformerManager.INSTANCE;
        this.data = new DefaultSessionData();
    }
    
    public DefaultRepositorySystemSession(final RepositorySystemSession session) {
        Objects.requireNonNull(session, "repository system session cannot be null");
        this.setOffline(session.isOffline());
        this.setIgnoreArtifactDescriptorRepositories(session.isIgnoreArtifactDescriptorRepositories());
        this.setResolutionErrorPolicy(session.getResolutionErrorPolicy());
        this.setArtifactDescriptorPolicy(session.getArtifactDescriptorPolicy());
        this.setChecksumPolicy(session.getChecksumPolicy());
        this.setUpdatePolicy(session.getUpdatePolicy());
        this.setLocalRepositoryManager(session.getLocalRepositoryManager());
        this.setWorkspaceReader(session.getWorkspaceReader());
        this.setRepositoryListener(session.getRepositoryListener());
        this.setTransferListener(session.getTransferListener());
        this.setSystemProperties(session.getSystemProperties());
        this.setUserProperties(session.getUserProperties());
        this.setConfigProperties(session.getConfigProperties());
        this.setMirrorSelector(session.getMirrorSelector());
        this.setProxySelector(session.getProxySelector());
        this.setAuthenticationSelector(session.getAuthenticationSelector());
        this.setArtifactTypeRegistry(session.getArtifactTypeRegistry());
        this.setDependencyTraverser(session.getDependencyTraverser());
        this.setDependencyManager(session.getDependencyManager());
        this.setDependencySelector(session.getDependencySelector());
        this.setVersionFilter(session.getVersionFilter());
        this.setDependencyGraphTransformer(session.getDependencyGraphTransformer());
        this.setFileTransformerManager(session.getFileTransformerManager());
        this.setData(session.getData());
        this.setCache(session.getCache());
    }
    
    @Override
    public boolean isOffline() {
        return this.offline;
    }
    
    public DefaultRepositorySystemSession setOffline(final boolean offline) {
        this.verifyStateForMutation();
        this.offline = offline;
        return this;
    }
    
    @Override
    public boolean isIgnoreArtifactDescriptorRepositories() {
        return this.ignoreArtifactDescriptorRepositories;
    }
    
    public DefaultRepositorySystemSession setIgnoreArtifactDescriptorRepositories(final boolean ignoreArtifactDescriptorRepositories) {
        this.verifyStateForMutation();
        this.ignoreArtifactDescriptorRepositories = ignoreArtifactDescriptorRepositories;
        return this;
    }
    
    @Override
    public ResolutionErrorPolicy getResolutionErrorPolicy() {
        return this.resolutionErrorPolicy;
    }
    
    public DefaultRepositorySystemSession setResolutionErrorPolicy(final ResolutionErrorPolicy resolutionErrorPolicy) {
        this.verifyStateForMutation();
        this.resolutionErrorPolicy = resolutionErrorPolicy;
        return this;
    }
    
    @Override
    public ArtifactDescriptorPolicy getArtifactDescriptorPolicy() {
        return this.artifactDescriptorPolicy;
    }
    
    public DefaultRepositorySystemSession setArtifactDescriptorPolicy(final ArtifactDescriptorPolicy artifactDescriptorPolicy) {
        this.verifyStateForMutation();
        this.artifactDescriptorPolicy = artifactDescriptorPolicy;
        return this;
    }
    
    @Override
    public String getChecksumPolicy() {
        return this.checksumPolicy;
    }
    
    public DefaultRepositorySystemSession setChecksumPolicy(final String checksumPolicy) {
        this.verifyStateForMutation();
        this.checksumPolicy = checksumPolicy;
        return this;
    }
    
    @Override
    public String getUpdatePolicy() {
        return this.updatePolicy;
    }
    
    public DefaultRepositorySystemSession setUpdatePolicy(final String updatePolicy) {
        this.verifyStateForMutation();
        this.updatePolicy = updatePolicy;
        return this;
    }
    
    @Override
    public LocalRepository getLocalRepository() {
        final LocalRepositoryManager lrm = this.getLocalRepositoryManager();
        return (lrm != null) ? lrm.getRepository() : null;
    }
    
    @Override
    public LocalRepositoryManager getLocalRepositoryManager() {
        return this.localRepositoryManager;
    }
    
    public DefaultRepositorySystemSession setLocalRepositoryManager(final LocalRepositoryManager localRepositoryManager) {
        this.verifyStateForMutation();
        this.localRepositoryManager = localRepositoryManager;
        return this;
    }
    
    @Override
    public FileTransformerManager getFileTransformerManager() {
        return this.fileTransformerManager;
    }
    
    public DefaultRepositorySystemSession setFileTransformerManager(final FileTransformerManager fileTransformerManager) {
        this.verifyStateForMutation();
        this.fileTransformerManager = fileTransformerManager;
        if (this.fileTransformerManager == null) {
            this.fileTransformerManager = NullFileTransformerManager.INSTANCE;
        }
        return this;
    }
    
    @Override
    public WorkspaceReader getWorkspaceReader() {
        return this.workspaceReader;
    }
    
    public DefaultRepositorySystemSession setWorkspaceReader(final WorkspaceReader workspaceReader) {
        this.verifyStateForMutation();
        this.workspaceReader = workspaceReader;
        return this;
    }
    
    @Override
    public RepositoryListener getRepositoryListener() {
        return this.repositoryListener;
    }
    
    public DefaultRepositorySystemSession setRepositoryListener(final RepositoryListener repositoryListener) {
        this.verifyStateForMutation();
        this.repositoryListener = repositoryListener;
        return this;
    }
    
    @Override
    public TransferListener getTransferListener() {
        return this.transferListener;
    }
    
    public DefaultRepositorySystemSession setTransferListener(final TransferListener transferListener) {
        this.verifyStateForMutation();
        this.transferListener = transferListener;
        return this;
    }
    
    private <T> Map<String, T> copySafe(final Map<?, ?> table, final Class<T> valueType) {
        Map<String, T> map;
        if (table == null || table.isEmpty()) {
            map = new HashMap<String, T>();
        }
        else {
            map = new HashMap<String, T>((int)(table.size() / 0.75f) + 1);
            for (final Map.Entry<?, ?> entry : table.entrySet()) {
                final Object key = entry.getKey();
                if (key instanceof String) {
                    final Object value = entry.getValue();
                    if (!valueType.isInstance(value)) {
                        continue;
                    }
                    map.put(key.toString(), valueType.cast(value));
                }
            }
        }
        return map;
    }
    
    @Override
    public Map<String, String> getSystemProperties() {
        return this.systemPropertiesView;
    }
    
    public DefaultRepositorySystemSession setSystemProperties(final Map<?, ?> systemProperties) {
        this.verifyStateForMutation();
        this.systemProperties = this.copySafe(systemProperties, String.class);
        this.systemPropertiesView = Collections.unmodifiableMap((Map<? extends String, ? extends String>)this.systemProperties);
        return this;
    }
    
    public DefaultRepositorySystemSession setSystemProperty(final String key, final String value) {
        this.verifyStateForMutation();
        if (value != null) {
            this.systemProperties.put(key, value);
        }
        else {
            this.systemProperties.remove(key);
        }
        return this;
    }
    
    @Override
    public Map<String, String> getUserProperties() {
        return this.userPropertiesView;
    }
    
    public DefaultRepositorySystemSession setUserProperties(final Map<?, ?> userProperties) {
        this.verifyStateForMutation();
        this.userProperties = this.copySafe(userProperties, String.class);
        this.userPropertiesView = Collections.unmodifiableMap((Map<? extends String, ? extends String>)this.userProperties);
        return this;
    }
    
    public DefaultRepositorySystemSession setUserProperty(final String key, final String value) {
        this.verifyStateForMutation();
        if (value != null) {
            this.userProperties.put(key, value);
        }
        else {
            this.userProperties.remove(key);
        }
        return this;
    }
    
    @Override
    public Map<String, Object> getConfigProperties() {
        return this.configPropertiesView;
    }
    
    public DefaultRepositorySystemSession setConfigProperties(final Map<?, ?> configProperties) {
        this.verifyStateForMutation();
        this.configProperties = this.copySafe(configProperties, Object.class);
        this.configPropertiesView = Collections.unmodifiableMap((Map<? extends String, ?>)this.configProperties);
        return this;
    }
    
    public DefaultRepositorySystemSession setConfigProperty(final String key, final Object value) {
        this.verifyStateForMutation();
        if (value != null) {
            this.configProperties.put(key, value);
        }
        else {
            this.configProperties.remove(key);
        }
        return this;
    }
    
    @Override
    public MirrorSelector getMirrorSelector() {
        return this.mirrorSelector;
    }
    
    public DefaultRepositorySystemSession setMirrorSelector(final MirrorSelector mirrorSelector) {
        this.verifyStateForMutation();
        this.mirrorSelector = mirrorSelector;
        if (this.mirrorSelector == null) {
            this.mirrorSelector = NullMirrorSelector.INSTANCE;
        }
        return this;
    }
    
    @Override
    public ProxySelector getProxySelector() {
        return this.proxySelector;
    }
    
    public DefaultRepositorySystemSession setProxySelector(final ProxySelector proxySelector) {
        this.verifyStateForMutation();
        this.proxySelector = proxySelector;
        if (this.proxySelector == null) {
            this.proxySelector = NullProxySelector.INSTANCE;
        }
        return this;
    }
    
    @Override
    public AuthenticationSelector getAuthenticationSelector() {
        return this.authenticationSelector;
    }
    
    public DefaultRepositorySystemSession setAuthenticationSelector(final AuthenticationSelector authenticationSelector) {
        this.verifyStateForMutation();
        this.authenticationSelector = authenticationSelector;
        if (this.authenticationSelector == null) {
            this.authenticationSelector = NullAuthenticationSelector.INSTANCE;
        }
        return this;
    }
    
    @Override
    public ArtifactTypeRegistry getArtifactTypeRegistry() {
        return this.artifactTypeRegistry;
    }
    
    public DefaultRepositorySystemSession setArtifactTypeRegistry(final ArtifactTypeRegistry artifactTypeRegistry) {
        this.verifyStateForMutation();
        this.artifactTypeRegistry = artifactTypeRegistry;
        if (this.artifactTypeRegistry == null) {
            this.artifactTypeRegistry = NullArtifactTypeRegistry.INSTANCE;
        }
        return this;
    }
    
    @Override
    public DependencyTraverser getDependencyTraverser() {
        return this.dependencyTraverser;
    }
    
    public DefaultRepositorySystemSession setDependencyTraverser(final DependencyTraverser dependencyTraverser) {
        this.verifyStateForMutation();
        this.dependencyTraverser = dependencyTraverser;
        return this;
    }
    
    @Override
    public DependencyManager getDependencyManager() {
        return this.dependencyManager;
    }
    
    public DefaultRepositorySystemSession setDependencyManager(final DependencyManager dependencyManager) {
        this.verifyStateForMutation();
        this.dependencyManager = dependencyManager;
        return this;
    }
    
    @Override
    public DependencySelector getDependencySelector() {
        return this.dependencySelector;
    }
    
    public DefaultRepositorySystemSession setDependencySelector(final DependencySelector dependencySelector) {
        this.verifyStateForMutation();
        this.dependencySelector = dependencySelector;
        return this;
    }
    
    @Override
    public VersionFilter getVersionFilter() {
        return this.versionFilter;
    }
    
    public DefaultRepositorySystemSession setVersionFilter(final VersionFilter versionFilter) {
        this.verifyStateForMutation();
        this.versionFilter = versionFilter;
        return this;
    }
    
    @Override
    public DependencyGraphTransformer getDependencyGraphTransformer() {
        return this.dependencyGraphTransformer;
    }
    
    public DefaultRepositorySystemSession setDependencyGraphTransformer(final DependencyGraphTransformer dependencyGraphTransformer) {
        this.verifyStateForMutation();
        this.dependencyGraphTransformer = dependencyGraphTransformer;
        return this;
    }
    
    @Override
    public SessionData getData() {
        return this.data;
    }
    
    public DefaultRepositorySystemSession setData(final SessionData data) {
        this.verifyStateForMutation();
        this.data = data;
        if (this.data == null) {
            this.data = new DefaultSessionData();
        }
        return this;
    }
    
    @Override
    public RepositoryCache getCache() {
        return this.cache;
    }
    
    public DefaultRepositorySystemSession setCache(final RepositoryCache cache) {
        this.verifyStateForMutation();
        this.cache = cache;
        return this;
    }
    
    public void setReadOnly() {
        this.readOnly = true;
    }
    
    private void verifyStateForMutation() {
        if (this.readOnly) {
            throw new IllegalStateException("repository system session is read-only");
        }
    }
    
    static class NullProxySelector implements ProxySelector
    {
        public static final ProxySelector INSTANCE;
        
        @Override
        public Proxy getProxy(final RemoteRepository repository) {
            Objects.requireNonNull(repository, "repository cannot be null");
            return repository.getProxy();
        }
        
        static {
            INSTANCE = new NullProxySelector();
        }
    }
    
    static class NullMirrorSelector implements MirrorSelector
    {
        public static final MirrorSelector INSTANCE;
        
        @Override
        public RemoteRepository getMirror(final RemoteRepository repository) {
            Objects.requireNonNull(repository, "repository cannot be null");
            return null;
        }
        
        static {
            INSTANCE = new NullMirrorSelector();
        }
    }
    
    static class NullAuthenticationSelector implements AuthenticationSelector
    {
        public static final AuthenticationSelector INSTANCE;
        
        @Override
        public Authentication getAuthentication(final RemoteRepository repository) {
            Objects.requireNonNull(repository, "repository cannot be null");
            return repository.getAuthentication();
        }
        
        static {
            INSTANCE = new NullAuthenticationSelector();
        }
    }
    
    static final class NullArtifactTypeRegistry implements ArtifactTypeRegistry
    {
        public static final ArtifactTypeRegistry INSTANCE;
        
        @Override
        public ArtifactType get(final String typeId) {
            return null;
        }
        
        static {
            INSTANCE = new NullArtifactTypeRegistry();
        }
    }
    
    static final class NullFileTransformerManager implements FileTransformerManager
    {
        public static final FileTransformerManager INSTANCE;
        
        @Override
        public Collection<FileTransformer> getTransformersForArtifact(final Artifact artifact) {
            return (Collection<FileTransformer>)Collections.emptyList();
        }
        
        static {
            INSTANCE = new NullFileTransformerManager();
        }
    }
}
