// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import java.util.function.Function;
import org.eclipse.aether.artifact.Artifact;
import java.util.ListIterator;
import java.util.Collections;
import org.eclipse.aether.graph.DefaultDependencyNode;
import org.eclipse.aether.util.artifact.ArtifactIdUtils;
import java.util.Iterator;
import java.util.HashSet;
import java.util.HashMap;
import org.eclipse.aether.RepositoryException;
import java.util.Collection;
import java.util.Map;
import java.util.List;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.graph.DependencyNode;
import java.util.Objects;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.collection.DependencyGraphTransformer;

public final class ConflictResolver implements DependencyGraphTransformer
{
    public static final String CONFIG_PROP_VERBOSE = "aether.conflictResolver.verbose";
    public static final String NODE_DATA_WINNER = "conflict.winner";
    public static final String NODE_DATA_ORIGINAL_SCOPE = "conflict.originalScope";
    public static final String NODE_DATA_ORIGINAL_OPTIONALITY = "conflict.originalOptionality";
    private final VersionSelector versionSelector;
    private final ScopeSelector scopeSelector;
    private final ScopeDeriver scopeDeriver;
    private final OptionalitySelector optionalitySelector;
    
    private static ConflictResolver.Verbosity getVerbosity(final RepositorySystemSession session) {
        final Object verbosityValue = session.getConfigProperties().get("aether.conflictResolver.verbose");
        if (verbosityValue instanceof Boolean) {
            return verbosityValue ? ConflictResolver.Verbosity.STANDARD : ConflictResolver.Verbosity.NONE;
        }
        if (verbosityValue instanceof String) {
            return Boolean.parseBoolean(verbosityValue.toString()) ? ConflictResolver.Verbosity.STANDARD : ConflictResolver.Verbosity.NONE;
        }
        if (verbosityValue instanceof ConflictResolver.Verbosity) {
            return (ConflictResolver.Verbosity)verbosityValue;
        }
        if (verbosityValue != null) {
            throw new IllegalArgumentException("Unsupported Verbosity configuration: " + verbosityValue);
        }
        return ConflictResolver.Verbosity.NONE;
    }
    
    public ConflictResolver(final VersionSelector versionSelector, final ScopeSelector scopeSelector, final OptionalitySelector optionalitySelector, final ScopeDeriver scopeDeriver) {
        this.versionSelector = Objects.requireNonNull(versionSelector, "version selector cannot be null");
        this.scopeSelector = Objects.requireNonNull(scopeSelector, "scope selector cannot be null");
        this.optionalitySelector = Objects.requireNonNull(optionalitySelector, "optionality selector cannot be null");
        this.scopeDeriver = Objects.requireNonNull(scopeDeriver, "scope deriver cannot be null");
    }
    
    @Override
    public DependencyNode transformGraph(final DependencyNode node, final DependencyGraphTransformationContext context) throws RepositoryException {
        Objects.requireNonNull(node, "node cannot be null");
        Objects.requireNonNull(context, "context cannot be null");
        List<?> sortedConflictIds = (List<?>)context.get(TransformationContextKeys.SORTED_CONFLICT_IDS);
        if (sortedConflictIds == null) {
            final ConflictIdSorter sorter = new ConflictIdSorter();
            sorter.transformGraph(node, context);
            sortedConflictIds = (List)context.get(TransformationContextKeys.SORTED_CONFLICT_IDS);
        }
        final Map<String, Object> stats = (Map<String, Object>)context.get(TransformationContextKeys.STATS);
        final long time1 = System.nanoTime();
        final Collection<Collection<?>> conflictIdCycles = (Collection<Collection<?>>)context.get(TransformationContextKeys.CYCLIC_CONFLICT_IDS);
        if (conflictIdCycles == null) {
            throw new RepositoryException("conflict id cycles have not been identified");
        }
        final Map<?, ?> conflictIds = (Map<?, ?>)context.get(TransformationContextKeys.CONFLICT_IDS);
        if (conflictIds == null) {
            throw new RepositoryException("conflict groups have not been identified");
        }
        final Map<Object, Collection<Object>> cyclicPredecessors = new HashMap<Object, Collection<Object>>();
        for (final Collection<?> cycle : conflictIdCycles) {
            for (final Object conflictId : cycle) {
                final Collection<Object> predecessors = cyclicPredecessors.computeIfAbsent(conflictId, k -> new HashSet());
                predecessors.addAll(cycle);
            }
        }
        final ConflictResolver.State state = new ConflictResolver.State(this, node, (Map)conflictIds, sortedConflictIds.size(), context);
        final Iterator<?> it = sortedConflictIds.iterator();
        while (it.hasNext()) {
            final Object conflictId2 = it.next();
            state.prepare(conflictId2, (Collection)cyclicPredecessors.get(conflictId2));
            this.gatherConflictItems(node, state);
            state.finish();
            if (!state.items.isEmpty()) {
                final ConflictResolver.ConflictContext ctx = state.conflictCtx;
                state.versionSelector.selectVersion(ctx);
                if (ctx.winner == null) {
                    throw new RepositoryException("conflict resolver did not select winner among " + state.items);
                }
                final DependencyNode winner = ctx.winner.node;
                state.scopeSelector.selectScope(ctx);
                if (ConflictResolver.Verbosity.NONE != state.verbosity) {
                    winner.setData("conflict.originalScope", winner.getDependency().getScope());
                }
                winner.setScope(ctx.scope);
                state.optionalitySelector.selectOptionality(ctx);
                if (ConflictResolver.Verbosity.NONE != state.verbosity) {
                    winner.setData("conflict.originalOptionality", winner.getDependency().isOptional());
                }
                winner.setOptional(ctx.optional);
                removeLosers(state);
            }
            state.winner();
            if (!it.hasNext() && !conflictIdCycles.isEmpty() && state.conflictCtx.winner != null) {
                final DependencyNode winner2 = state.conflictCtx.winner.node;
                state.prepare((Object)state, (Collection)null);
                this.gatherConflictItems(winner2, state);
            }
        }
        if (stats != null) {
            final long time2 = System.nanoTime();
            stats.put("ConflictResolver.totalTime", time2 - time1);
            stats.put("ConflictResolver.conflictItemCount", state.totalConflictItems);
        }
        return node;
    }
    
    private boolean gatherConflictItems(final DependencyNode node, final ConflictResolver.State state) throws RepositoryException {
        final Object conflictId = state.conflictIds.get(node);
        if (state.currentId.equals(conflictId)) {
            state.add(node);
        }
        else {
            if (state.loser(node, conflictId)) {
                return false;
            }
            if (state.push(node, conflictId)) {
                final Iterator<DependencyNode> it = node.getChildren().iterator();
                while (it.hasNext()) {
                    final DependencyNode child = it.next();
                    if (!this.gatherConflictItems(child, state)) {
                        it.remove();
                    }
                }
                state.pop();
            }
        }
        return true;
    }
    
    private static void removeLosers(final ConflictResolver.State state) {
        final ConflictResolver.ConflictItem winner = state.conflictCtx.winner;
        final String winnerArtifactId = ArtifactIdUtils.toId(winner.node.getArtifact());
        List<DependencyNode> previousParent = null;
        ListIterator<DependencyNode> childIt = null;
        final HashSet<String> toRemoveIds = new HashSet<String>();
        for (final ConflictResolver.ConflictItem item : state.items) {
            if (item == winner) {
                continue;
            }
            if (item.parent != previousParent) {
                childIt = item.parent.listIterator();
                previousParent = item.parent;
            }
            while (childIt.hasNext()) {
                final DependencyNode child = childIt.next();
                if (child == item.node) {
                    if (ConflictResolver.Verbosity.NONE == state.verbosity) {
                        childIt.remove();
                        break;
                    }
                    if (ConflictResolver.Verbosity.STANDARD == state.verbosity) {
                        final String childArtifactId = ArtifactIdUtils.toId(child.getArtifact());
                        if (!Objects.equals(winnerArtifactId, childArtifactId)) {
                            toRemoveIds.add(childArtifactId);
                        }
                    }
                    final DependencyNode loser = (DependencyNode)new DefaultDependencyNode(child);
                    loser.setData("conflict.winner", winner.node);
                    loser.setData("conflict.originalScope", loser.getDependency().getScope());
                    loser.setData("conflict.originalOptionality", loser.getDependency().isOptional());
                    loser.setScope(item.getScopes().iterator().next());
                    loser.setChildren(Collections.emptyList());
                    childIt.set(loser);
                    item.node = loser;
                    break;
                }
            }
        }
        if (ConflictResolver.Verbosity.STANDARD == state.verbosity && !toRemoveIds.isEmpty()) {
            previousParent = null;
            for (final ConflictResolver.ConflictItem item : state.items) {
                if (item == winner) {
                    continue;
                }
                if (item.parent != previousParent) {
                    childIt = item.parent.listIterator();
                    previousParent = item.parent;
                }
                while (childIt.hasNext()) {
                    final DependencyNode child = childIt.next();
                    if (child == item.node) {
                        final String childArtifactId = ArtifactIdUtils.toId(child.getArtifact());
                        if (toRemoveIds.contains(childArtifactId) && relatedSiblingsCount(child.getArtifact(), item.parent) > 1L) {
                            childIt.remove();
                            break;
                        }
                        break;
                    }
                }
            }
        }
    }
    
    private static long relatedSiblingsCount(final Artifact artifact, final List<DependencyNode> parent) {
        final String ga = artifact.getGroupId() + ":" + artifact.getArtifactId();
        return parent.stream().map((Function<? super Object, ?>)DependencyNode::getArtifact).filter(a -> ga.equals(a.getGroupId() + ":" + a.getArtifactId())).count();
    }
    
    public abstract static class VersionSelector
    {
        public VersionSelector getInstance(final DependencyNode root, final DependencyGraphTransformationContext context) throws RepositoryException {
            return this;
        }
        
        public abstract void selectVersion(final ConflictResolver.ConflictContext p0) throws RepositoryException;
    }
    
    public abstract static class ScopeSelector
    {
        public ScopeSelector getInstance(final DependencyNode root, final DependencyGraphTransformationContext context) throws RepositoryException {
            return this;
        }
        
        public abstract void selectScope(final ConflictResolver.ConflictContext p0) throws RepositoryException;
    }
    
    public abstract static class ScopeDeriver
    {
        public ScopeDeriver getInstance(final DependencyNode root, final DependencyGraphTransformationContext context) throws RepositoryException {
            return this;
        }
        
        public abstract void deriveScope(final ConflictResolver.ScopeContext p0) throws RepositoryException;
    }
    
    public abstract static class OptionalitySelector
    {
        public OptionalitySelector getInstance(final DependencyNode root, final DependencyGraphTransformationContext context) throws RepositoryException {
            return this;
        }
        
        public abstract void selectOptionality(final ConflictResolver.ConflictContext p0) throws RepositoryException;
    }
}
