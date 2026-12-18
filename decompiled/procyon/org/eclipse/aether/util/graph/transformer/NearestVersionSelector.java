// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import java.util.Objects;
import org.eclipse.aether.graph.DependencyFilter;
import java.util.List;
import java.util.Collection;
import org.eclipse.aether.graph.DependencyVisitor;
import org.eclipse.aether.util.graph.visitor.TreeDependencyVisitor;
import org.eclipse.aether.util.graph.visitor.PathRecordingDependencyVisitor;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.collection.UnsolvableVersionConflictException;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.version.VersionConstraint;
import org.eclipse.aether.graph.DependencyNode;
import java.util.Iterator;

public final class NearestVersionSelector extends ConflictResolver.VersionSelector
{
    @Override
    public void selectVersion(final ConflictResolver.ConflictContext context) throws RepositoryException {
        final NearestVersionSelector.ConflictGroup group = new NearestVersionSelector.ConflictGroup();
        for (final ConflictResolver.ConflictItem item : context.getItems()) {
            final DependencyNode node = item.getNode();
            final VersionConstraint constraint = node.getVersionConstraint();
            boolean backtrack = false;
            final boolean hardConstraint = constraint.getRange() != null;
            if (hardConstraint && group.constraints.add(constraint) && group.winner != null && !constraint.containsVersion(group.winner.getNode().getVersion())) {
                backtrack = true;
            }
            if (this.isAcceptable(group, node.getVersion())) {
                group.candidates.add(item);
                if (backtrack) {
                    this.backtrack(group, context);
                }
                else {
                    if (group.winner != null && !this.isNearer(item, group.winner)) {
                        continue;
                    }
                    group.winner = item;
                }
            }
            else {
                if (!backtrack) {
                    continue;
                }
                this.backtrack(group, context);
            }
        }
        context.setWinner(group.winner);
    }
    
    private void backtrack(final NearestVersionSelector.ConflictGroup group, final ConflictResolver.ConflictContext context) throws UnsolvableVersionConflictException {
        group.winner = null;
        final Iterator<ConflictResolver.ConflictItem> it = group.candidates.iterator();
        while (it.hasNext()) {
            final ConflictResolver.ConflictItem candidate = it.next();
            if (!this.isAcceptable(group, candidate.getNode().getVersion())) {
                it.remove();
            }
            else {
                if (group.winner != null && !this.isNearer(candidate, group.winner)) {
                    continue;
                }
                group.winner = candidate;
            }
        }
        if (group.winner == null) {
            throw this.newFailure(context);
        }
    }
    
    private boolean isAcceptable(final NearestVersionSelector.ConflictGroup group, final Version version) {
        for (final VersionConstraint constraint : group.constraints) {
            if (!constraint.containsVersion(version)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean isNearer(final ConflictResolver.ConflictItem item1, final ConflictResolver.ConflictItem item2) {
        if (item1.isSibling(item2)) {
            return item1.getNode().getVersion().compareTo((Object)item2.getNode().getVersion()) > 0;
        }
        return item1.getDepth() < item2.getDepth();
    }
    
    private UnsolvableVersionConflictException newFailure(final ConflictResolver.ConflictContext context) {
        final DependencyFilter filter = (node, parents) -> {
            Objects.requireNonNull(node, "node cannot be null");
            Objects.requireNonNull(parents, "parents cannot be null");
            return context.isIncluded(node);
        };
        final PathRecordingDependencyVisitor visitor = new PathRecordingDependencyVisitor(filter);
        context.getRoot().accept((DependencyVisitor)new TreeDependencyVisitor((DependencyVisitor)visitor));
        return new UnsolvableVersionConflictException(visitor.getPaths());
    }
}
