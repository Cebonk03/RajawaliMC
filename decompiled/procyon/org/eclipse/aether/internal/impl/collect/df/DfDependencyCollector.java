// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.collect.df;

import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.graph.DefaultDependencyNode;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
import java.util.Collection;
import org.eclipse.aether.internal.impl.collect.DefaultDependencyCycle;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.internal.impl.collect.PremanagedDependency;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collections;
import java.util.Iterator;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.collection.DependencyCollectionContext;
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
@Named("df")
public class DfDependencyCollector extends DependencyCollectorDelegate implements Service
{
    public static final String NAME = "df";
    
    @Deprecated
    public DfDependencyCollector() {
    }
    
    @Inject
    public DfDependencyCollector(final RemoteRepositoryManager remoteRepositoryManager, final ArtifactDescriptorReader artifactDescriptorReader, final VersionRangeResolver versionRangeResolver) {
        super(remoteRepositoryManager, artifactDescriptorReader, versionRangeResolver);
    }
    
    @Override
    protected void doCollectDependencies(final RepositorySystemSession session, final RequestTrace trace, final DataPool pool, final DefaultDependencyCollectionContext context, final DefaultVersionFilterContext versionContext, final CollectRequest request, final DependencyNode node, final List<RemoteRepository> repositories, final List<Dependency> dependencies, final List<Dependency> managedDependencies, final DependencyCollectorDelegate.Results results) {
        final NodeStack nodes = new NodeStack();
        nodes.push(node);
        final DfDependencyCollector.Args args = new DfDependencyCollector.Args(session, pool, nodes, context, versionContext, request);
        this.process(args, trace, results, dependencies, repositories, (session.getDependencySelector() != null) ? session.getDependencySelector().deriveChildSelector((DependencyCollectionContext)context) : null, (session.getDependencyManager() != null) ? session.getDependencyManager().deriveChildManager((DependencyCollectionContext)context) : null, (session.getDependencyTraverser() != null) ? session.getDependencyTraverser().deriveChildTraverser((DependencyCollectionContext)context) : null, (session.getVersionFilter() != null) ? session.getVersionFilter().deriveChildFilter((DependencyCollectionContext)context) : null);
    }
    
    private void process(final DfDependencyCollector.Args args, final RequestTrace trace, final DependencyCollectorDelegate.Results results, final List<Dependency> dependencies, final List<RemoteRepository> repositories, final DependencySelector depSelector, final DependencyManager depManager, final DependencyTraverser depTraverser, final VersionFilter verFilter) {
        for (final Dependency dependency : dependencies) {
            this.processDependency(args, trace, results, repositories, depSelector, depManager, depTraverser, verFilter, dependency);
        }
    }
    
    private void processDependency(final DfDependencyCollector.Args args, final RequestTrace trace, final DependencyCollectorDelegate.Results results, final List<RemoteRepository> repositories, final DependencySelector depSelector, final DependencyManager depManager, final DependencyTraverser depTraverser, final VersionFilter verFilter, final Dependency dependency) {
        final List<Artifact> relocations = Collections.emptyList();
        this.processDependency(args, trace, results, repositories, depSelector, depManager, depTraverser, verFilter, dependency, relocations, false);
    }
    
    private void processDependency(final DfDependencyCollector.Args args, final RequestTrace parent, final DependencyCollectorDelegate.Results results, final List<RemoteRepository> repositories, final DependencySelector depSelector, final DependencyManager depManager, final DependencyTraverser depTraverser, final VersionFilter verFilter, Dependency dependency, final List<Artifact> relocations, final boolean disableVersionManagement) {
        if (depSelector != null && !depSelector.selectDependency(dependency)) {
            return;
        }
        final RequestTrace trace = this.collectStepTrace(parent, args.request.getRequestContext(), args.nodes.nodes, dependency);
        final PremanagedDependency preManaged = PremanagedDependency.create(depManager, dependency, disableVersionManagement, args.premanagedState);
        dependency = preManaged.getManagedDependency();
        final boolean noDescriptor = DependencyCollectorDelegate.isLackingDescriptor(dependency.getArtifact());
        final boolean traverse = !noDescriptor && (depTraverser == null || depTraverser.traverseDependency(dependency));
        VersionRangeResult rangeResult;
        List<? extends Version> versions;
        try {
            final VersionRangeRequest rangeRequest = DependencyCollectorDelegate.createVersionRangeRequest(args.request.getRequestContext(), trace, repositories, dependency);
            rangeResult = this.cachedResolveRangeResult(rangeRequest, args.pool, args.session);
            versions = DependencyCollectorDelegate.filterVersions(dependency, rangeResult, verFilter, args.versionContext);
        }
        catch (final VersionRangeResolutionException e) {
            results.addException(dependency, (Exception)e, (List)args.nodes.nodes);
            return;
        }
        for (final Version version : versions) {
            final Artifact originalArtifact = dependency.getArtifact().setVersion(version.toString());
            Dependency d = dependency.setArtifact(originalArtifact);
            final ArtifactDescriptorRequest descriptorRequest = DependencyCollectorDelegate.createArtifactDescriptorRequest(args.request.getRequestContext(), trace, repositories, d);
            final ArtifactDescriptorResult descriptorResult = this.getArtifactDescriptorResult(args, results, noDescriptor, d, descriptorRequest);
            if (descriptorResult != null) {
                d = d.setArtifact(descriptorResult.getArtifact());
                final DependencyNode node = args.nodes.top();
                final int cycleEntry = DefaultDependencyCycle.find((List)args.nodes.nodes, d.getArtifact());
                if (cycleEntry >= 0) {
                    results.addCycle((List)args.nodes.nodes, cycleEntry, d);
                    final DependencyNode cycleNode = args.nodes.get(cycleEntry);
                    if (cycleNode.getDependency() != null) {
                        final DefaultDependencyNode child = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult, cycleNode);
                        node.getChildren().add((DependencyNode)child);
                        continue;
                    }
                }
                if (!descriptorResult.getRelocations().isEmpty()) {
                    final boolean disableVersionManagementSubsequently = originalArtifact.getGroupId().equals(d.getArtifact().getGroupId()) && originalArtifact.getArtifactId().equals(d.getArtifact().getArtifactId());
                    this.processDependency(args, parent, results, repositories, depSelector, depManager, depTraverser, verFilter, d, descriptorResult.getRelocations(), disableVersionManagementSubsequently);
                    return;
                }
                d = args.pool.intern(d.setArtifact(args.pool.intern(d.getArtifact())));
                final List<RemoteRepository> repos = DependencyCollectorDelegate.getRemoteRepositories(rangeResult.getRepository(version), repositories);
                final DefaultDependencyNode child = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult.getAliases(), repos, args.request.getRequestContext());
                node.getChildren().add((DependencyNode)child);
                final boolean recurse = traverse && !descriptorResult.getDependencies().isEmpty();
                if (!recurse) {
                    continue;
                }
                this.doRecurse(args, parent, results, repositories, depSelector, depManager, depTraverser, verFilter, d, descriptorResult, child);
            }
            else {
                final DependencyNode node = args.nodes.top();
                final List<RemoteRepository> repos2 = DependencyCollectorDelegate.getRemoteRepositories(rangeResult.getRepository(version), repositories);
                final DefaultDependencyNode child2 = DependencyCollectorDelegate.createDependencyNode(relocations, preManaged, rangeResult, version, d, null, repos2, args.request.getRequestContext());
                node.getChildren().add((DependencyNode)child2);
            }
        }
    }
    
    private void doRecurse(final DfDependencyCollector.Args args, final RequestTrace trace, final DependencyCollectorDelegate.Results results, final List<RemoteRepository> repositories, final DependencySelector depSelector, final DependencyManager depManager, final DependencyTraverser depTraverser, final VersionFilter verFilter, final Dependency d, final ArtifactDescriptorResult descriptorResult, final DefaultDependencyNode child) {
        final DefaultDependencyCollectionContext context = args.collectionContext;
        context.set(d, descriptorResult.getManagedDependencies());
        final DependencySelector childSelector = (depSelector != null) ? depSelector.deriveChildSelector((DependencyCollectionContext)context) : null;
        final DependencyManager childManager = (depManager != null) ? depManager.deriveChildManager((DependencyCollectionContext)context) : null;
        final DependencyTraverser childTraverser = (depTraverser != null) ? depTraverser.deriveChildTraverser((DependencyCollectionContext)context) : null;
        final VersionFilter childFilter = (verFilter != null) ? verFilter.deriveChildFilter((DependencyCollectionContext)context) : null;
        final List<RemoteRepository> childRepos = args.ignoreRepos ? repositories : this.remoteRepositoryManager.aggregateRepositories(args.session, repositories, descriptorResult.getRepositories(), true);
        final Object key = args.pool.toKey(d.getArtifact(), (List)childRepos, childSelector, childManager, childTraverser, childFilter);
        final List<DependencyNode> children = args.pool.getChildren(key);
        if (children == null) {
            args.pool.putChildren(key, child.getChildren());
            args.nodes.push((DependencyNode)child);
            this.process(args, trace, results, descriptorResult.getDependencies(), childRepos, childSelector, childManager, childTraverser, childFilter);
            args.nodes.pop();
        }
        else {
            child.setChildren((List)children);
        }
    }
    
    private ArtifactDescriptorResult getArtifactDescriptorResult(final DfDependencyCollector.Args args, final DependencyCollectorDelegate.Results results, final boolean noDescriptor, final Dependency d, final ArtifactDescriptorRequest descriptorRequest) {
        return noDescriptor ? new ArtifactDescriptorResult(descriptorRequest) : this.resolveCachedArtifactDescriptor(args.pool, descriptorRequest, args.session, d, results, args);
    }
    
    private ArtifactDescriptorResult resolveCachedArtifactDescriptor(final DataPool pool, final ArtifactDescriptorRequest descriptorRequest, final RepositorySystemSession session, final Dependency d, final DependencyCollectorDelegate.Results results, final DfDependencyCollector.Args args) {
        final Object key = pool.toKey(descriptorRequest);
        ArtifactDescriptorResult descriptorResult = pool.getDescriptor(key, descriptorRequest);
        if (descriptorResult == null) {
            try {
                descriptorResult = this.descriptorReader.readArtifactDescriptor(session, descriptorRequest);
                pool.putDescriptor(key, descriptorResult);
                return descriptorResult;
            }
            catch (final ArtifactDescriptorException e) {
                results.addException(d, (Exception)e, (List)args.nodes.nodes);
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
