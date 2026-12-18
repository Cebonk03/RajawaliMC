// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.collect;

import java.util.Collections;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.artifact.Artifact;
import java.util.Iterator;
import java.util.Collection;
import java.util.HashSet;
import java.util.ArrayList;
import org.eclipse.aether.DefaultRepositorySystemSession;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.resolution.VersionRangeResult;
import java.util.Map;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.util.graph.transformer.TransformationContextKeys;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.graph.DefaultDependencyNode;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.resolution.VersionRangeRequest;
import java.util.LinkedHashMap;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.slf4j.LoggerFactory;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.impl.ArtifactDescriptorReader;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.slf4j.Logger;
import org.eclipse.aether.impl.DependencyCollector;

public abstract class DependencyCollectorDelegate implements DependencyCollector
{
    protected static final String CONFIG_PROP_MAX_EXCEPTIONS = "aether.dependencyCollector.maxExceptions";
    protected static final int CONFIG_PROP_MAX_EXCEPTIONS_DEFAULT = 50;
    protected static final String CONFIG_PROP_MAX_CYCLES = "aether.dependencyCollector.maxCycles";
    protected static final int CONFIG_PROP_MAX_CYCLES_DEFAULT = 10;
    protected final Logger logger;
    protected RemoteRepositoryManager remoteRepositoryManager;
    protected ArtifactDescriptorReader descriptorReader;
    protected VersionRangeResolver versionRangeResolver;
    
    @Deprecated
    protected DependencyCollectorDelegate() {
        this.logger = LoggerFactory.getLogger(this.getClass());
    }
    
    protected DependencyCollectorDelegate(final RemoteRepositoryManager remoteRepositoryManager, final ArtifactDescriptorReader artifactDescriptorReader, final VersionRangeResolver versionRangeResolver) {
        this.logger = LoggerFactory.getLogger(this.getClass());
        this.setRemoteRepositoryManager(remoteRepositoryManager);
        this.setArtifactDescriptorReader(artifactDescriptorReader);
        this.setVersionRangeResolver(versionRangeResolver);
    }
    
    public void initService(final ServiceLocator locator) {
        this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
        this.setArtifactDescriptorReader(locator.getService(ArtifactDescriptorReader.class));
        this.setVersionRangeResolver(locator.getService(VersionRangeResolver.class));
    }
    
    public DependencyCollector setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository manager cannot be null");
        return this;
    }
    
    public DependencyCollector setArtifactDescriptorReader(final ArtifactDescriptorReader artifactDescriptorReader) {
        this.descriptorReader = Objects.requireNonNull(artifactDescriptorReader, "artifact descriptor reader cannot be null");
        return this;
    }
    
    public DependencyCollector setVersionRangeResolver(final VersionRangeResolver versionRangeResolver) {
        this.versionRangeResolver = Objects.requireNonNull(versionRangeResolver, "version range resolver cannot be null");
        return this;
    }
    
    @Override
    public final CollectResult collectDependencies(RepositorySystemSession session, final CollectRequest request) throws DependencyCollectionException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        session = this.optimizeSession(session);
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final CollectResult result = new CollectResult(request);
        final DependencyTraverser depTraverser = session.getDependencyTraverser();
        final VersionFilter verFilter = session.getVersionFilter();
        Dependency root = request.getRoot();
        List<RemoteRepository> repositories = request.getRepositories();
        List<Dependency> dependencies = request.getDependencies();
        List<Dependency> managedDependencies = request.getManagedDependencies();
        final Map<String, Object> stats = new LinkedHashMap<String, Object>();
        final long time1 = System.nanoTime();
        DefaultDependencyNode node;
        if (root != null) {
            VersionRangeResult rangeResult;
            List<? extends Version> versions;
            try {
                final VersionRangeRequest rangeRequest = new VersionRangeRequest(root.getArtifact(), request.getRepositories(), request.getRequestContext());
                rangeRequest.setTrace(trace);
                rangeResult = this.versionRangeResolver.resolveVersionRange(session, rangeRequest);
                versions = filterVersions(root, rangeResult, verFilter, new DefaultVersionFilterContext(session));
            }
            catch (final VersionRangeResolutionException e) {
                result.addException((Exception)e);
                throw new DependencyCollectionException(result, e.getMessage());
            }
            final Version version = (Version)versions.get(versions.size() - 1);
            root = root.setArtifact(root.getArtifact().setVersion(version.toString()));
            ArtifactDescriptorResult descriptorResult;
            try {
                final ArtifactDescriptorRequest descriptorRequest = new ArtifactDescriptorRequest();
                descriptorRequest.setArtifact(root.getArtifact());
                descriptorRequest.setRepositories(request.getRepositories());
                descriptorRequest.setRequestContext(request.getRequestContext());
                descriptorRequest.setTrace(trace);
                if (isLackingDescriptor(root.getArtifact())) {
                    descriptorResult = new ArtifactDescriptorResult(descriptorRequest);
                }
                else {
                    descriptorResult = this.descriptorReader.readArtifactDescriptor(session, descriptorRequest);
                }
            }
            catch (final ArtifactDescriptorException e2) {
                result.addException((Exception)e2);
                throw new DependencyCollectionException(result, e2.getMessage());
            }
            root = root.setArtifact(descriptorResult.getArtifact());
            if (!session.isIgnoreArtifactDescriptorRepositories()) {
                repositories = this.remoteRepositoryManager.aggregateRepositories(session, repositories, descriptorResult.getRepositories(), true);
            }
            dependencies = this.mergeDeps(dependencies, descriptorResult.getDependencies());
            managedDependencies = this.mergeDeps(managedDependencies, descriptorResult.getManagedDependencies());
            node = new DefaultDependencyNode(root);
            node.setRequestContext(request.getRequestContext());
            node.setRelocations(descriptorResult.getRelocations());
            node.setVersionConstraint(rangeResult.getVersionConstraint());
            node.setVersion(version);
            node.setAliases(descriptorResult.getAliases());
            node.setRepositories(request.getRepositories());
        }
        else {
            node = new DefaultDependencyNode(request.getRootArtifact());
            node.setRequestContext(request.getRequestContext());
            node.setRepositories(request.getRepositories());
        }
        result.setRoot((DependencyNode)node);
        final boolean traverse = root == null || depTraverser == null || depTraverser.traverseDependency(root);
        String errorPath = null;
        if (traverse && !dependencies.isEmpty()) {
            final DataPool pool = new DataPool(session);
            final DefaultDependencyCollectionContext context = new DefaultDependencyCollectionContext(session, request.getRootArtifact(), root, (List)managedDependencies);
            final DefaultVersionFilterContext versionContext = new DefaultVersionFilterContext(session);
            final DependencyCollectorDelegate.Results results = new DependencyCollectorDelegate.Results(result, session);
            this.doCollectDependencies(session, trace, pool, context, versionContext, request, (DependencyNode)node, repositories, dependencies, managedDependencies, results);
            errorPath = results.getErrorPath();
        }
        final long time2 = System.nanoTime();
        final DependencyGraphTransformer transformer = session.getDependencyGraphTransformer();
        if (transformer != null) {
            try {
                final DefaultDependencyGraphTransformationContext context2 = new DefaultDependencyGraphTransformationContext(session);
                context2.put(TransformationContextKeys.STATS, (Object)stats);
                result.setRoot(transformer.transformGraph((DependencyNode)node, (DependencyGraphTransformationContext)context2));
            }
            catch (final RepositoryException e3) {
                result.addException((Exception)e3);
            }
        }
        final long time3 = System.nanoTime();
        if (this.logger.isDebugEnabled()) {
            stats.put(this.getClass().getSimpleName() + ".collectTime", time2 - time1);
            stats.put(this.getClass().getSimpleName() + ".transformTime", time3 - time2);
            this.logger.debug("Dependency collection stats {}", stats);
        }
        if (errorPath != null) {
            throw new DependencyCollectionException(result, "Failed to collect dependencies at " + errorPath);
        }
        if (!result.getExceptions().isEmpty()) {
            throw new DependencyCollectionException(result);
        }
        return result;
    }
    
    protected RequestTrace collectStepTrace(final RequestTrace trace, final String context, final List<DependencyNode> path, final Dependency node) {
        return RequestTrace.newChild(trace, (Object)new CollectStepDataImpl(context, (List)path, node));
    }
    
    protected abstract void doCollectDependencies(final RepositorySystemSession p0, final RequestTrace p1, final DataPool p2, final DefaultDependencyCollectionContext p3, final DefaultVersionFilterContext p4, final CollectRequest p5, final DependencyNode p6, final List<RemoteRepository> p7, final List<Dependency> p8, final List<Dependency> p9, final DependencyCollectorDelegate.Results p10);
    
    protected RepositorySystemSession optimizeSession(final RepositorySystemSession session) {
        final DefaultRepositorySystemSession optimized = new DefaultRepositorySystemSession(session);
        optimized.setArtifactTypeRegistry(CachingArtifactTypeRegistry.newInstance(session));
        return optimized;
    }
    
    protected List<Dependency> mergeDeps(final List<Dependency> dominant, final List<Dependency> recessive) {
        List<Dependency> result;
        if (dominant == null || dominant.isEmpty()) {
            result = recessive;
        }
        else if (recessive == null || recessive.isEmpty()) {
            result = dominant;
        }
        else {
            final int initialCapacity = dominant.size() + recessive.size();
            result = new ArrayList<Dependency>(initialCapacity);
            final Collection<String> ids = new HashSet<String>(initialCapacity, 1.0f);
            for (final Dependency dependency : dominant) {
                ids.add(getId(dependency.getArtifact()));
                result.add(dependency);
            }
            for (final Dependency dependency : recessive) {
                if (!ids.contains(getId(dependency.getArtifact()))) {
                    result.add(dependency);
                }
            }
        }
        return result;
    }
    
    protected static String getId(final Artifact a) {
        return a.getGroupId() + ':' + a.getArtifactId() + ':' + a.getClassifier() + ':' + a.getExtension();
    }
    
    protected static DefaultDependencyNode createDependencyNode(final List<Artifact> relocations, final PremanagedDependency preManaged, final VersionRangeResult rangeResult, final Version version, final Dependency d, final Collection<Artifact> aliases, final List<RemoteRepository> repos, final String requestContext) {
        final DefaultDependencyNode child = new DefaultDependencyNode(d);
        preManaged.applyTo(child);
        child.setRelocations((List)relocations);
        child.setVersionConstraint(rangeResult.getVersionConstraint());
        child.setVersion(version);
        child.setAliases((Collection)aliases);
        child.setRepositories((List)repos);
        child.setRequestContext(requestContext);
        return child;
    }
    
    protected static DefaultDependencyNode createDependencyNode(final List<Artifact> relocations, final PremanagedDependency preManaged, final VersionRangeResult rangeResult, final Version version, final Dependency d, final ArtifactDescriptorResult descriptorResult, final DependencyNode cycleNode) {
        final DefaultDependencyNode child = createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult.getAliases(), cycleNode.getRepositories(), cycleNode.getRequestContext());
        child.setChildren((List)cycleNode.getChildren());
        return child;
    }
    
    protected static ArtifactDescriptorRequest createArtifactDescriptorRequest(final String requestContext, final RequestTrace requestTrace, final List<RemoteRepository> repositories, final Dependency d) {
        final ArtifactDescriptorRequest descriptorRequest = new ArtifactDescriptorRequest();
        descriptorRequest.setArtifact(d.getArtifact());
        descriptorRequest.setRepositories((List)repositories);
        descriptorRequest.setRequestContext(requestContext);
        descriptorRequest.setTrace(requestTrace);
        return descriptorRequest;
    }
    
    protected static VersionRangeRequest createVersionRangeRequest(final String requestContext, final RequestTrace requestTrace, final List<RemoteRepository> repositories, final Dependency dependency) {
        final VersionRangeRequest rangeRequest = new VersionRangeRequest();
        rangeRequest.setArtifact(dependency.getArtifact());
        rangeRequest.setRepositories((List)repositories);
        rangeRequest.setRequestContext(requestContext);
        rangeRequest.setTrace(requestTrace);
        return rangeRequest;
    }
    
    protected VersionRangeResult cachedResolveRangeResult(final VersionRangeRequest rangeRequest, final DataPool pool, final RepositorySystemSession session) throws VersionRangeResolutionException {
        final Object key = pool.toKey(rangeRequest);
        VersionRangeResult rangeResult = pool.getConstraint(key, rangeRequest);
        if (rangeResult == null) {
            rangeResult = this.versionRangeResolver.resolveVersionRange(session, rangeRequest);
            pool.putConstraint(key, rangeResult);
        }
        return rangeResult;
    }
    
    protected static boolean isLackingDescriptor(final Artifact artifact) {
        return artifact.getProperty("localPath", null) != null;
    }
    
    protected static List<RemoteRepository> getRemoteRepositories(final ArtifactRepository repository, final List<RemoteRepository> repositories) {
        if (repository instanceof RemoteRepository) {
            return Collections.singletonList(repository);
        }
        if (repository != null) {
            return Collections.emptyList();
        }
        return repositories;
    }
    
    protected static List<? extends Version> filterVersions(final Dependency dependency, final VersionRangeResult rangeResult, final VersionFilter verFilter, final DefaultVersionFilterContext verContext) throws VersionRangeResolutionException {
        if (rangeResult.getVersions().isEmpty()) {
            throw new VersionRangeResolutionException(rangeResult, "No versions available for " + dependency.getArtifact() + " within specified range");
        }
        List<? extends Version> versions;
        if (verFilter != null && rangeResult.getVersionConstraint().getRange() != null) {
            verContext.set(dependency, rangeResult);
            try {
                verFilter.filterVersions((VersionFilter.VersionFilterContext)verContext);
            }
            catch (final RepositoryException e) {
                throw new VersionRangeResolutionException(rangeResult, "Failed to filter versions for " + dependency.getArtifact(), e);
            }
            versions = verContext.get();
            if (versions.isEmpty()) {
                throw new VersionRangeResolutionException(rangeResult, "No acceptable versions for " + dependency.getArtifact() + ": " + rangeResult.getVersions());
            }
        }
        else {
            versions = rangeResult.getVersions();
        }
        return versions;
    }
}
