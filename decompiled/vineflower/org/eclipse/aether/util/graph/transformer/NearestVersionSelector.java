package org.eclipse.aether.util.graph.transformer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.UnsolvableVersionConflictException;
import org.eclipse.aether.graph.DependencyFilter;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.util.graph.visitor.PathRecordingDependencyVisitor;
import org.eclipse.aether.util.graph.visitor.TreeDependencyVisitor;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.version.VersionConstraint;

public final class NearestVersionSelector extends ConflictResolver.VersionSelector {
   @Override
   public void selectVersion(ConflictResolver.ConflictContext context) throws RepositoryException {
      NearestVersionSelector.ConflictGroup group = new NearestVersionSelector.ConflictGroup();

      for (ConflictResolver.ConflictItem item : context.getItems()) {
         DependencyNode node = item.getNode();
         VersionConstraint constraint = node.getVersionConstraint();
         boolean backtrack = false;
         boolean hardConstraint = constraint.getRange() != null;
         if (hardConstraint && group.constraints.add(constraint) && group.winner != null && !constraint.containsVersion(group.winner.getNode().getVersion())) {
            backtrack = true;
         }

         if (this.isAcceptable(group, node.getVersion())) {
            group.candidates.add(item);
            if (backtrack) {
               this.backtrack(group, context);
            } else if (group.winner == null || this.isNearer(item, group.winner)) {
               group.winner = item;
            }
         } else if (backtrack) {
            this.backtrack(group, context);
         }
      }

      context.setWinner(group.winner);
   }

   private void backtrack(NearestVersionSelector.ConflictGroup group, ConflictResolver.ConflictContext context) throws UnsolvableVersionConflictException {
      group.winner = null;
      Iterator<ConflictResolver.ConflictItem> it = group.candidates.iterator();

      while (it.hasNext()) {
         ConflictResolver.ConflictItem candidate = it.next();
         if (!this.isAcceptable(group, candidate.getNode().getVersion())) {
            it.remove();
         } else if (group.winner == null || this.isNearer(candidate, group.winner)) {
            group.winner = candidate;
         }
      }

      if (group.winner == null) {
         throw this.newFailure(context);
      }
   }

   private boolean isAcceptable(NearestVersionSelector.ConflictGroup group, Version version) {
      for (VersionConstraint constraint : group.constraints) {
         if (!constraint.containsVersion(version)) {
            return false;
         }
      }

      return true;
   }

   private boolean isNearer(ConflictResolver.ConflictItem item1, ConflictResolver.ConflictItem item2) {
      return item1.isSibling(item2) ? item1.getNode().getVersion().compareTo(item2.getNode().getVersion()) > 0 : item1.getDepth() < item2.getDepth();
   }

   private UnsolvableVersionConflictException newFailure(ConflictResolver.ConflictContext context) {
      DependencyFilter filter = (node, parents) -> {
         Objects.requireNonNull(node, "node cannot be null");
         Objects.requireNonNull(parents, "parents cannot be null");
         return context.isIncluded(node);
      };
      PathRecordingDependencyVisitor visitor = new PathRecordingDependencyVisitor(filter);
      context.getRoot().accept(new TreeDependencyVisitor(visitor));
      return new UnsolvableVersionConflictException(visitor.getPaths());
   }

   static final class ConflictGroup {
      final Collection<VersionConstraint> constraints = new HashSet<>();
      final Collection<ConflictResolver.ConflictItem> candidates = new ArrayList<>(64);
      ConflictResolver.ConflictItem winner;

      @Override
      public String toString() {
         return String.valueOf(this.winner);
      }
   }
}
