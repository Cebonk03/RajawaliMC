// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.collect.bf;

import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import java.util.Map;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.artifact.ArtifactType;
import java.util.stream.Stream;
import org.eclipse.aether.resolution.VersionRangeRequest;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.aether.graph.DefaultDependencyNode;
import java.util.Set;
import org.eclipse.aether.resolution.VersionRangeResult;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.Collection;
import org.eclipse.aether.internal.impl.collect.DefaultDependencyCycle;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.artifact.Artifact;
import java.util.Iterator;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.internal.impl.collect.PremanagedDependency;
import java.util.Collections;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.util.concurrency.ExecutorUtils;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.internal.impl.collect.DefaultVersionFilterContext;
import org.eclipse.aether.internal.impl.collect.DefaultDependencyCollectionContext;
import org.eclipse.aether.internal.impl.collect.DataPool;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Inject;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.impl.ArtifactDescriptorReader;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.internal.impl.collect.DependencyCollectorDelegate;

@Singleton
@Named("bf")
public class BfDependencyCollector extends DependencyCollectorDelegate implements Service
{
    public static final String NAME = "bf";
    static final String CONFIG_PROP_SKIPPER = "aether.dependencyCollector.bf.skipper";
    static final boolean CONFIG_PROP_SKIPPER_DEFAULT = true;
    static final String CONFIG_PROP_THREADS = "aether.dependencyCollector.bf.threads";
    
    @Deprecated
    public BfDependencyCollector() {
    }
    
    @Inject
    public BfDependencyCollector(final RemoteRepositoryManager remoteRepositoryManager, final ArtifactDescriptorReader artifactDescriptorReader, final VersionRangeResolver versionRangeResolver) {
        super(remoteRepositoryManager, artifactDescriptorReader, versionRangeResolver);
    }
    
    @Override
    protected void doCollectDependencies(final RepositorySystemSession session, final RequestTrace trace, final DataPool pool, final DefaultDependencyCollectionContext context, final DefaultVersionFilterContext versionContext, final CollectRequest request, final DependencyNode node, final List<RemoteRepository> repositories, final List<Dependency> dependencies, final List<Dependency> managedDependencies, final DependencyCollectorDelegate.Results results) {
        final boolean useSkip = ConfigUtils.getBoolean(session, true, "aether.dependencyCollector.bf.skipper");
        final int nThreads = ExecutorUtils.threadCount(session, 5, new String[] { "aether.dependencyCollector.bf.threads", "maven.artifact.threads" });
        this.logger.debug("Using thread pool with {} threads to resolve descriptors.", (Object)nThreads);
        if (useSkip) {
            this.logger.debug("Collector skip mode enabled");
        }
        try (final DependencyResolutionSkipper skipper = useSkip ? DependencyResolutionSkipper.defaultSkipper() : DependencyResolutionSkipper.neverSkipper();
             final BfDependencyCollector.ParallelDescriptorResolver parallelDescriptorResolver = new BfDependencyCollector.ParallelDescriptorResolver(nThreads)) {
            final BfDependencyCollector.Args args = new BfDependencyCollector.Args(session, pool, context, versionContext, request, skipper, parallelDescriptorResolver);
            final DependencySelector rootDepSelector = (session.getDependencySelector() != null) ? session.getDependencySelector().deriveChildSelector((DependencyCollectionContext)context) : null;
            final DependencyManager rootDepManager = (session.getDependencyManager() != null) ? session.getDependencyManager().deriveChildManager((DependencyCollectionContext)context) : null;
            final DependencyTraverser rootDepTraverser = (session.getDependencyTraverser() != null) ? session.getDependencyTraverser().deriveChildTraverser((DependencyCollectionContext)context) : null;
            final VersionFilter rootVerFilter = (session.getVersionFilter() != null) ? session.getVersionFilter().deriveChildFilter((DependencyCollectionContext)context) : null;
            final List<DependencyNode> parents = Collections.singletonList(node);
            for (final Dependency dependency : dependencies) {
                final RequestTrace childTrace = this.collectStepTrace(trace, args.request.getRequestContext(), parents, dependency);
                final DependencyProcessingContext processingContext = new DependencyProcessingContext(rootDepSelector, rootDepManager, rootDepTraverser, rootVerFilter, childTrace, (List)repositories, (List)managedDependencies, (List)parents, dependency, PremanagedDependency.create(rootDepManager, dependency, false, args.premanagedState));
                if (!this.filter(processingContext)) {
                    processingContext.withDependency(processingContext.premanagedDependency.getManagedDependency());
                    this.resolveArtifactDescriptorAsync(args, processingContext, results);
                    args.dependencyProcessingQueue.add(processingContext);
                }
            }
            while (!args.dependencyProcessingQueue.isEmpty()) {
                this.processDependency(args, results, args.dependencyProcessingQueue.remove(), Collections.emptyList(), false);
            }
        }
    }
    
    private void processDependency(final BfDependencyCollector.Args args, final DependencyCollectorDelegate.Results results, final DependencyProcessingContext context, final List<Artifact> relocations, final boolean disableVersionManagement) {
        final Dependency dependency = context.dependency;
        final PremanagedDependency preManaged = context.premanagedDependency;
        final boolean noDescriptor = DependencyCollectorDelegate.isLackingDescriptor(dependency.getArtifact());
        final boolean traverse = !noDescriptor && (context.depTraverser == null || context.depTraverser.traverseDependency(dependency));
        final Future<BfDependencyCollector.DescriptorResolutionResult> resolutionResultFuture = args.resolver.find(dependency.getArtifact());
        BfDependencyCollector.DescriptorResolutionResult resolutionResult;
        VersionRangeResult rangeResult;
        try {
            resolutionResult = resolutionResultFuture.get();
            rangeResult = resolutionResult.rangeResult;
        }
        catch (final Exception e) {
            results.addException(dependency, e, context.parents);
            return;
        }
        final Set<Version> versions = resolutionResult.descriptors.keySet();
        for (final Version version : versions) {
            final Artifact originalArtifact = dependency.getArtifact().setVersion(version.toString());
            Dependency d = dependency.setArtifact(originalArtifact);
            final ArtifactDescriptorResult descriptorResult = resolutionResult.descriptors.get(version);
            if (descriptorResult != null) {
                d = d.setArtifact(descriptorResult.getArtifact());
                final int cycleEntry = DefaultDependencyCycle.find(context.parents, d.getArtifact());
                if (cycleEntry >= 0) {
                    results.addCycle(context.parents, cycleEntry, d);
                    final DependencyNode cycleNode = context.parents.get(cycleEntry);
                    if (cycleNode.getDependency() != null) {
                        final DefaultDependencyNode child = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult, cycleNode);
                        context.getParent().getChildren().add((DependencyNode)child);
                        continue;
                    }
                }
                if (!descriptorResult.getRelocations().isEmpty()) {
                    final boolean disableVersionManagementSubsequently = originalArtifact.getGroupId().equals(d.getArtifact().getGroupId()) && originalArtifact.getArtifactId().equals(d.getArtifact().getArtifactId());
                    final PremanagedDependency premanagedDependency = PremanagedDependency.create(context.depManager, d, disableVersionManagementSubsequently, args.premanagedState);
                    final DependencyProcessingContext relocatedContext = new DependencyProcessingContext(context.depSelector, context.depManager, context.depTraverser, context.verFilter, context.trace, context.repositories, descriptorResult.getManagedDependencies(), context.parents, d, premanagedDependency);
                    if (!this.filter(relocatedContext)) {
                        relocatedContext.withDependency(premanagedDependency.getManagedDependency());
                        this.resolveArtifactDescriptorAsync(args, relocatedContext, results);
                        this.processDependency(args, results, relocatedContext, descriptorResult.getRelocations(), disableVersionManagementSubsequently);
                    }
                    return;
                }
                d = args.pool.intern(d.setArtifact(args.pool.intern(d.getArtifact())));
                final List<RemoteRepository> repos = DependencyCollectorDelegate.getRemoteRepositories(rangeResult.getRepository(version), context.repositories);
                final DefaultDependencyNode child = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult.getAliases(), repos, args.request.getRequestContext());
                context.getParent().getChildren().add((DependencyNode)child);
                final boolean recurse = traverse && !descriptorResult.getDependencies().isEmpty();
                final DependencyProcessingContext parentContext = context.withDependency(d);
                if (recurse) {
                    this.doRecurse(args, parentContext, descriptorResult, child, results, disableVersionManagement);
                }
                else {
                    if (args.skipper.skipResolution((DependencyNode)child, parentContext.parents)) {
                        continue;
                    }
                    final List<DependencyNode> parents = new ArrayList<DependencyNode>(parentContext.parents.size() + 1);
                    parents.addAll(parentContext.parents);
                    parents.add((DependencyNode)child);
                    args.skipper.cache((DependencyNode)child, parents);
                }
            }
            else {
                final List<RemoteRepository> repos2 = DependencyCollectorDelegate.getRemoteRepositories(rangeResult.getRepository(version), context.repositories);
                final DefaultDependencyNode child2 = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, null, repos2, args.request.getRequestContext());
                context.getParent().getChildren().add((DependencyNode)child2);
            }
        }
    }
    
    private void doRecurse(final BfDependencyCollector.Args args, final DependencyProcessingContext parentContext, final ArtifactDescriptorResult descriptorResult, final DefaultDependencyNode child, final DependencyCollectorDelegate.Results results, final boolean disableVersionManagement) {
        final DefaultDependencyCollectionContext context = args.collectionContext;
        context.set(parentContext.dependency, descriptorResult.getManagedDependencies());
        final DependencySelector childSelector = (parentContext.depSelector != null) ? parentContext.depSelector.deriveChildSelector((DependencyCollectionContext)context) : null;
        final DependencyManager childManager = (parentContext.depManager != null) ? parentContext.depManager.deriveChildManager((DependencyCollectionContext)context) : null;
        final DependencyTraverser childTraverser = (parentContext.depTraverser != null) ? parentContext.depTraverser.deriveChildTraverser((DependencyCollectionContext)context) : null;
        final VersionFilter childFilter = (parentContext.verFilter != null) ? parentContext.verFilter.deriveChildFilter((DependencyCollectionContext)context) : null;
        final List<RemoteRepository> childRepos = args.ignoreRepos ? parentContext.repositories : this.remoteRepositoryManager.aggregateRepositories(args.session, parentContext.repositories, descriptorResult.getRepositories(), true);
        final Object key = args.pool.toKey(parentContext.dependency.getArtifact(), (List)childRepos, childSelector, childManager, childTraverser, childFilter);
        final List<DependencyNode> children = args.pool.getChildren(key);
        if (children == null) {
            final boolean skipResolution = args.skipper.skipResolution((DependencyNode)child, parentContext.parents);
            if (!skipResolution) {
                final List<DependencyNode> parents = new ArrayList<DependencyNode>(parentContext.parents.size() + 1);
                parents.addAll(parentContext.parents);
                parents.add((DependencyNode)child);
                for (final Dependency dependency : descriptorResult.getDependencies()) {
                    final RequestTrace childTrace = this.collectStepTrace(parentContext.trace, args.request.getRequestContext(), parents, dependency);
                    final PremanagedDependency premanagedDependency = PremanagedDependency.create(childManager, dependency, disableVersionManagement, args.premanagedState);
                    final DependencyProcessingContext processingContext = new DependencyProcessingContext(childSelector, childManager, childTraverser, childFilter, childTrace, (List)childRepos, descriptorResult.getManagedDependencies(), (List)parents, dependency, premanagedDependency);
                    if (!this.filter(processingContext)) {
                        processingContext.withDependency(processingContext.premanagedDependency.getManagedDependency());
                        this.resolveArtifactDescriptorAsync(args, processingContext, results);
                        args.dependencyProcessingQueue.add(processingContext);
                    }
                }
                args.pool.putChildren(key, child.getChildren());
                args.skipper.cache((DependencyNode)child, parents);
            }
        }
        else {
            child.setChildren((List)children);
        }
    }
    
    private boolean filter(final DependencyProcessingContext context) {
        return context.depSelector != null && !context.depSelector.selectDependency(context.dependency);
    }
    
    private void resolveArtifactDescriptorAsync(final BfDependencyCollector.Args args, final DependencyProcessingContext context, final DependencyCollectorDelegate.Results results) {
        final Dependency dependency = context.dependency;
        args.resolver.resolveDescriptors(dependency.getArtifact(), () -> {
            final VersionRangeRequest rangeRequest = DependencyCollectorDelegate.createVersionRangeRequest(args.request.getRequestContext(), context.trace, context.repositories, dependency);
            final VersionRangeResult rangeResult = this.cachedResolveRangeResult(rangeRequest, args.pool, args.session);
            final List<? extends Version> versions = DependencyCollectorDelegate.filterVersions(dependency, rangeResult, context.verFilter, args.versionContext);
            Collections.reverse(versions);
            final ConcurrentHashMap descriptors = new ConcurrentHashMap<Version, ArtifactDescriptorResult>(versions.size());
            final Stream stream = (versions.size() > 1) ? versions.parallelStream() : versions.stream();
            stream.forEach(version -> Optional.ofNullable(this.resolveDescriptorForVersion(args, context, results, dependency, version)).ifPresent(r -> descriptors.put(version, r)));
            final BfDependencyCollector.DescriptorResolutionResult resolutionResult = new BfDependencyCollector.DescriptorResolutionResult(dependency.getArtifact(), rangeResult);
            versions.forEach(version -> resolutionResult.descriptors.put(version, descriptors.get(version)));
            resolutionResult.flatten().forEach(dr -> args.resolver.cacheVersionRangeDescriptor(dr.artifact, dr));
            return resolutionResult;
        });
    }
    
    private ArtifactDescriptorResult resolveDescriptorForVersion(final BfDependencyCollector.Args args, final DependencyProcessingContext context, final DependencyCollectorDelegate.Results results, final Dependency dependency, final Version version) {
        final Artifact original = dependency.getArtifact();
        final Artifact newArtifact = (Artifact)new DefaultArtifact(original.getGroupId(), original.getArtifactId(), original.getClassifier(), original.getExtension(), version.toString(), (Map)original.getProperties(), (ArtifactType)null);
        final Dependency newDependency = new Dependency(newArtifact, dependency.getScope(), Boolean.valueOf(dependency.isOptional()), dependency.getExclusions());
        final DependencyProcessingContext newContext = context.copy();
        final ArtifactDescriptorRequest descriptorRequest = DependencyCollectorDelegate.createArtifactDescriptorRequest(args.request.getRequestContext(), context.trace, newContext.repositories, newDependency);
        return DependencyCollectorDelegate.isLackingDescriptor(newArtifact) ? new ArtifactDescriptorResult(descriptorRequest) : this.resolveCachedArtifactDescriptor(args.pool, descriptorRequest, args.session, newContext.withDependency(newDependency), results);
    }
    
    private ArtifactDescriptorResult resolveCachedArtifactDescriptor(final DataPool pool, final ArtifactDescriptorRequest descriptorRequest, final RepositorySystemSession session, final DependencyProcessingContext context, final DependencyCollectorDelegate.Results results) {
        final Object key = pool.toKey(descriptorRequest);
        ArtifactDescriptorResult descriptorResult = pool.getDescriptor(key, descriptorRequest);
        if (descriptorResult == null) {
            try {
                descriptorResult = this.descriptorReader.readArtifactDescriptor(session, descriptorRequest);
                pool.putDescriptor(key, descriptorResult);
                return descriptorResult;
            }
            catch (final ArtifactDescriptorException e) {
                results.addException(context.dependency, (Exception)e, context.parents);
                pool.putDescriptor(key, e);
                return null;
            }
        }
        if (descriptorResult == DataPool.NO_DESCRIPTOR) {
            return null;
        }
        return descriptorResult;
    }
}
