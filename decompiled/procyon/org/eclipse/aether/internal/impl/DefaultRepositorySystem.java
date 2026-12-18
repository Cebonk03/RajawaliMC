// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.Authentication;
import java.util.ArrayList;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.deployment.DeploymentException;
import org.eclipse.aether.deployment.DeployResult;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.installation.InstallationException;
import org.eclipse.aether.installation.InstallResult;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.artifact.Artifact;
import java.util.Iterator;
import org.eclipse.aether.graph.DependencyFilter;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.util.graph.visitor.TreeDependencyVisitor;
import org.eclipse.aether.graph.DependencyVisitor;
import org.eclipse.aether.util.graph.visitor.FilteringDependencyVisitor;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.resolution.MetadataResult;
import org.eclipse.aether.resolution.MetadataRequest;
import java.util.List;
import java.util.Collection;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.log.LoggerFactory;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.impl.RepositorySystemLifecycle;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.LocalRepositoryProvider;
import org.eclipse.aether.impl.Deployer;
import org.eclipse.aether.impl.Installer;
import org.eclipse.aether.impl.DependencyCollector;
import org.eclipse.aether.impl.ArtifactDescriptorReader;
import org.eclipse.aether.impl.MetadataResolver;
import org.eclipse.aether.impl.ArtifactResolver;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.impl.VersionResolver;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.RepositorySystem;

@Singleton
@Named
public class DefaultRepositorySystem implements RepositorySystem, Service
{
    private final AtomicBoolean shutdown;
    private VersionResolver versionResolver;
    private VersionRangeResolver versionRangeResolver;
    private ArtifactResolver artifactResolver;
    private MetadataResolver metadataResolver;
    private ArtifactDescriptorReader artifactDescriptorReader;
    private DependencyCollector dependencyCollector;
    private Installer installer;
    private Deployer deployer;
    private LocalRepositoryProvider localRepositoryProvider;
    private SyncContextFactory syncContextFactory;
    private RemoteRepositoryManager remoteRepositoryManager;
    private RepositorySystemLifecycle repositorySystemLifecycle;
    
    @Deprecated
    public DefaultRepositorySystem() {
        this.shutdown = new AtomicBoolean(false);
    }
    
    @Inject
    public DefaultRepositorySystem(final VersionResolver versionResolver, final VersionRangeResolver versionRangeResolver, final ArtifactResolver artifactResolver, final MetadataResolver metadataResolver, final ArtifactDescriptorReader artifactDescriptorReader, final DependencyCollector dependencyCollector, final Installer installer, final Deployer deployer, final LocalRepositoryProvider localRepositoryProvider, final SyncContextFactory syncContextFactory, final RemoteRepositoryManager remoteRepositoryManager, final RepositorySystemLifecycle repositorySystemLifecycle) {
        this.shutdown = new AtomicBoolean(false);
        this.setVersionResolver(versionResolver);
        this.setVersionRangeResolver(versionRangeResolver);
        this.setArtifactResolver(artifactResolver);
        this.setMetadataResolver(metadataResolver);
        this.setArtifactDescriptorReader(artifactDescriptorReader);
        this.setDependencyCollector(dependencyCollector);
        this.setInstaller(installer);
        this.setDeployer(deployer);
        this.setLocalRepositoryProvider(localRepositoryProvider);
        this.setSyncContextFactory(syncContextFactory);
        this.setRemoteRepositoryManager(remoteRepositoryManager);
        this.setRepositorySystemLifecycle(repositorySystemLifecycle);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setVersionResolver(locator.getService(VersionResolver.class));
        this.setVersionRangeResolver(locator.getService(VersionRangeResolver.class));
        this.setArtifactResolver(locator.getService(ArtifactResolver.class));
        this.setMetadataResolver(locator.getService(MetadataResolver.class));
        this.setArtifactDescriptorReader(locator.getService(ArtifactDescriptorReader.class));
        this.setDependencyCollector(locator.getService(DependencyCollector.class));
        this.setInstaller(locator.getService(Installer.class));
        this.setDeployer(locator.getService(Deployer.class));
        this.setLocalRepositoryProvider(locator.getService(LocalRepositoryProvider.class));
        this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
        this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
        this.setRepositorySystemLifecycle(locator.getService(RepositorySystemLifecycle.class));
    }
    
    @Deprecated
    public DefaultRepositorySystem setLoggerFactory(final LoggerFactory loggerFactory) {
        return this;
    }
    
    public DefaultRepositorySystem setVersionResolver(final VersionResolver versionResolver) {
        this.versionResolver = Objects.requireNonNull(versionResolver, "version resolver cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setVersionRangeResolver(final VersionRangeResolver versionRangeResolver) {
        this.versionRangeResolver = Objects.requireNonNull(versionRangeResolver, "version range resolver cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setArtifactResolver(final ArtifactResolver artifactResolver) {
        this.artifactResolver = Objects.requireNonNull(artifactResolver, "artifact resolver cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setMetadataResolver(final MetadataResolver metadataResolver) {
        this.metadataResolver = Objects.requireNonNull(metadataResolver, "metadata resolver cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setArtifactDescriptorReader(final ArtifactDescriptorReader artifactDescriptorReader) {
        this.artifactDescriptorReader = Objects.requireNonNull(artifactDescriptorReader, "artifact descriptor reader cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setDependencyCollector(final DependencyCollector dependencyCollector) {
        this.dependencyCollector = Objects.requireNonNull(dependencyCollector, "dependency collector cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setInstaller(final Installer installer) {
        this.installer = Objects.requireNonNull(installer, "installer cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setDeployer(final Deployer deployer) {
        this.deployer = Objects.requireNonNull(deployer, "deployer cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setLocalRepositoryProvider(final LocalRepositoryProvider localRepositoryProvider) {
        this.localRepositoryProvider = Objects.requireNonNull(localRepositoryProvider, "local repository provider cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
        return this;
    }
    
    public DefaultRepositorySystem setRepositorySystemLifecycle(final RepositorySystemLifecycle repositorySystemLifecycle) {
        this.repositorySystemLifecycle = Objects.requireNonNull(repositorySystemLifecycle, "repository system lifecycle cannot be null");
        return this;
    }
    
    @Override
    public VersionResult resolveVersion(final RepositorySystemSession session, final VersionRequest request) throws VersionResolutionException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.versionResolver.resolveVersion(session, request);
    }
    
    @Override
    public VersionRangeResult resolveVersionRange(final RepositorySystemSession session, final VersionRangeRequest request) throws VersionRangeResolutionException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.versionRangeResolver.resolveVersionRange(session, request);
    }
    
    @Override
    public ArtifactDescriptorResult readArtifactDescriptor(final RepositorySystemSession session, final ArtifactDescriptorRequest request) throws ArtifactDescriptorException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.artifactDescriptorReader.readArtifactDescriptor(session, request);
    }
    
    @Override
    public ArtifactResult resolveArtifact(final RepositorySystemSession session, final ArtifactRequest request) throws ArtifactResolutionException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.artifactResolver.resolveArtifact(session, request);
    }
    
    @Override
    public List<ArtifactResult> resolveArtifacts(final RepositorySystemSession session, final Collection<? extends ArtifactRequest> requests) throws ArtifactResolutionException {
        this.validateSession(session);
        Objects.requireNonNull(requests, "requests cannot be null");
        return this.artifactResolver.resolveArtifacts(session, requests);
    }
    
    @Override
    public List<MetadataResult> resolveMetadata(final RepositorySystemSession session, final Collection<? extends MetadataRequest> requests) {
        this.validateSession(session);
        Objects.requireNonNull(requests, "requests cannot be null");
        return this.metadataResolver.resolveMetadata(session, requests);
    }
    
    @Override
    public CollectResult collectDependencies(final RepositorySystemSession session, final CollectRequest request) throws DependencyCollectionException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.dependencyCollector.collectDependencies(session, request);
    }
    
    @Override
    public DependencyResult resolveDependencies(final RepositorySystemSession session, final DependencyRequest request) throws DependencyResolutionException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final DependencyResult result = new DependencyResult(request);
        DependencyCollectionException dce = null;
        ArtifactResolutionException are = null;
        if (request.getRoot() != null) {
            result.setRoot(request.getRoot());
        }
        else {
            if (request.getCollectRequest() == null) {
                throw new NullPointerException("dependency node and collect request cannot be null");
            }
            CollectResult collectResult;
            try {
                request.getCollectRequest().setTrace(trace);
                collectResult = this.dependencyCollector.collectDependencies(session, request.getCollectRequest());
            }
            catch (final DependencyCollectionException e) {
                dce = e;
                collectResult = e.getResult();
            }
            result.setRoot(collectResult.getRoot());
            result.setCycles(collectResult.getCycles());
            result.setCollectExceptions(collectResult.getExceptions());
        }
        final ArtifactRequestBuilder builder = new ArtifactRequestBuilder(trace);
        final DependencyFilter filter = request.getFilter();
        DependencyVisitor visitor = (DependencyVisitor)((filter != null) ? new FilteringDependencyVisitor((DependencyVisitor)builder, filter) : builder);
        visitor = (DependencyVisitor)new TreeDependencyVisitor(visitor);
        if (result.getRoot() != null) {
            result.getRoot().accept(visitor);
        }
        final List<ArtifactRequest> requests = builder.getRequests();
        List<ArtifactResult> results;
        try {
            results = this.artifactResolver.resolveArtifacts(session, requests);
        }
        catch (final ArtifactResolutionException e2) {
            are = e2;
            results = e2.getResults();
        }
        result.setArtifactResults((List)results);
        this.updateNodesWithResolvedArtifacts(results);
        if (dce != null) {
            throw new DependencyResolutionException(result, dce);
        }
        if (are != null) {
            throw new DependencyResolutionException(result, are);
        }
        return result;
    }
    
    private void updateNodesWithResolvedArtifacts(final List<ArtifactResult> results) {
        for (final ArtifactResult result : results) {
            final Artifact artifact = result.getArtifact();
            if (artifact != null) {
                result.getRequest().getDependencyNode().setArtifact(artifact);
            }
        }
    }
    
    @Override
    public InstallResult install(final RepositorySystemSession session, final InstallRequest request) throws InstallationException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.installer.install(session, request);
    }
    
    @Override
    public DeployResult deploy(final RepositorySystemSession session, final DeployRequest request) throws DeploymentException {
        this.validateSession(session);
        Objects.requireNonNull(request, "request cannot be null");
        return this.deployer.deploy(session, request);
    }
    
    @Override
    public LocalRepositoryManager newLocalRepositoryManager(final RepositorySystemSession session, final LocalRepository localRepository) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(localRepository, "localRepository cannot be null");
        try {
            return this.localRepositoryProvider.newLocalRepositoryManager(session, localRepository);
        }
        catch (final NoLocalRepositoryManagerException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
    
    @Override
    public SyncContext newSyncContext(final RepositorySystemSession session, final boolean shared) {
        this.validateSession(session);
        return this.syncContextFactory.newInstance(session, shared);
    }
    
    @Override
    public List<RemoteRepository> newResolutionRepositories(final RepositorySystemSession session, List<RemoteRepository> repositories) {
        this.validateSession(session);
        this.validateRepositories(repositories);
        repositories = this.remoteRepositoryManager.aggregateRepositories(session, new ArrayList<RemoteRepository>(), repositories, true);
        return repositories;
    }
    
    @Override
    public RemoteRepository newDeploymentRepository(final RepositorySystemSession session, final RemoteRepository repository) {
        this.validateSession(session);
        Objects.requireNonNull(repository, "repository cannot be null");
        final RemoteRepository.Builder builder = new RemoteRepository.Builder(repository);
        final Authentication auth = session.getAuthenticationSelector().getAuthentication(repository);
        builder.setAuthentication(auth);
        final Proxy proxy = session.getProxySelector().getProxy(repository);
        builder.setProxy(proxy);
        return builder.build();
    }
    
    @Override
    public void addOnSystemEndedHandler(final Runnable handler) {
        this.repositorySystemLifecycle.addOnSystemEndedHandler(handler);
    }
    
    @Override
    public void shutdown() {
        if (this.shutdown.compareAndSet(false, true)) {
            this.repositorySystemLifecycle.systemEnded();
        }
    }
    
    private void validateSession(final RepositorySystemSession session) {
        Objects.requireNonNull(session, "repository system session cannot be null");
        this.invalidSession(session.getLocalRepositoryManager(), "local repository manager");
        this.invalidSession(session.getSystemProperties(), "system properties");
        this.invalidSession(session.getUserProperties(), "user properties");
        this.invalidSession(session.getConfigProperties(), "config properties");
        this.invalidSession(session.getMirrorSelector(), "mirror selector");
        this.invalidSession(session.getProxySelector(), "proxy selector");
        this.invalidSession(session.getAuthenticationSelector(), "authentication selector");
        this.invalidSession(session.getArtifactTypeRegistry(), "artifact type registry");
        this.invalidSession(session.getData(), "data");
        if (this.shutdown.get()) {
            throw new IllegalStateException("repository system is already shut down");
        }
    }
    
    private void validateRepositories(final List<RemoteRepository> repositories) {
        Objects.requireNonNull(repositories, "repositories cannot be null");
        for (final RemoteRepository repository : repositories) {
            Objects.requireNonNull(repository, "repository cannot be null");
        }
    }
    
    private void invalidSession(final Object obj, final String name) {
        Objects.requireNonNull(obj, "repository system session's " + name + " cannot be null");
    }
}
