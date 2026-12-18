package org.eclipse.aether.util.graph.transformer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.graph.DefaultDependencyNode;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.util.artifact.ArtifactIdUtils;

public final class ConflictResolver implements DependencyGraphTransformer {
   public static final String CONFIG_PROP_VERBOSE = "aether.conflictResolver.verbose";
   public static final String NODE_DATA_WINNER = "conflict.winner";
   public static final String NODE_DATA_ORIGINAL_SCOPE = "conflict.originalScope";
   public static final String NODE_DATA_ORIGINAL_OPTIONALITY = "conflict.originalOptionality";
   private final ConflictResolver.VersionSelector versionSelector;
   private final ConflictResolver.ScopeSelector scopeSelector;
   private final ConflictResolver.ScopeDeriver scopeDeriver;
   private final ConflictResolver.OptionalitySelector optionalitySelector;

   private static ConflictResolver.Verbosity getVerbosity(RepositorySystemSession session) {
      Object verbosityValue = session.getConfigProperties().get("aether.conflictResolver.verbose");
      if (verbosityValue instanceof Boolean) {
         return (Boolean)verbosityValue ? ConflictResolver.Verbosity.STANDARD : ConflictResolver.Verbosity.NONE;
      } else if (verbosityValue instanceof String) {
         return Boolean.parseBoolean(verbosityValue.toString()) ? ConflictResolver.Verbosity.STANDARD : ConflictResolver.Verbosity.NONE;
      } else if (verbosityValue instanceof ConflictResolver.Verbosity) {
         return (ConflictResolver.Verbosity)verbosityValue;
      } else if (verbosityValue != null) {
         throw new IllegalArgumentException("Unsupported Verbosity configuration: " + verbosityValue);
      } else {
         return ConflictResolver.Verbosity.NONE;
      }
   }

   public ConflictResolver(
      ConflictResolver.VersionSelector versionSelector,
      ConflictResolver.ScopeSelector scopeSelector,
      ConflictResolver.OptionalitySelector optionalitySelector,
      ConflictResolver.ScopeDeriver scopeDeriver
   ) {
      this.versionSelector = Objects.requireNonNull(versionSelector, "version selector cannot be null");
      this.scopeSelector = Objects.requireNonNull(scopeSelector, "scope selector cannot be null");
      this.optionalitySelector = Objects.requireNonNull(optionalitySelector, "optionality selector cannot be null");
      this.scopeDeriver = Objects.requireNonNull(scopeDeriver, "scope deriver cannot be null");
   }

   @Override
   public DependencyNode transformGraph(DependencyNode node, DependencyGraphTransformationContext context) throws RepositoryException {
      Objects.requireNonNull(node, "node cannot be null");
      Objects.requireNonNull(context, "context cannot be null");
      List<?> sortedConflictIds = (List<?>)context.get(TransformationContextKeys.SORTED_CONFLICT_IDS);
      if (sortedConflictIds == null) {
         ConflictIdSorter sorter = new ConflictIdSorter();
         sorter.transformGraph(node, context);
         sortedConflictIds = (List<?>)context.get(TransformationContextKeys.SORTED_CONFLICT_IDS);
      }

      Map<String, Object> stats = (Map<String, Object>)context.get(TransformationContextKeys.STATS);
      long time1 = System.nanoTime();
      Collection<Collection<?>> conflictIdCycles = (Collection<Collection<?>>)context.get(TransformationContextKeys.CYCLIC_CONFLICT_IDS);
      if (conflictIdCycles == null) {
         throw new RepositoryException("conflict id cycles have not been identified");
      }

      Map<?, ?> conflictIds = (Map<?, ?>)context.get(TransformationContextKeys.CONFLICT_IDS);
      if (conflictIds == null) {
         throw new RepositoryException("conflict groups have not been identified");
      }

      Map<Object, Collection<Object>> cyclicPredecessors = new HashMap<>();

      for (Collection<?> cycle : conflictIdCycles) {
         for (Object conflictId : cycle) {
            Collection<Object> predecessors = cyclicPredecessors.computeIfAbsent(conflictId, k -> new HashSet<>());
            predecessors.addAll((Collection<? extends Object>)cycle);
         }
      }

      ConflictResolver.State state = new ConflictResolver.State(node, conflictIds, sortedConflictIds.size(), context);
      Iterator<?> it = sortedConflictIds.iterator();

      while (it.hasNext()) {
         Object conflictId = it.next();
         state.prepare(conflictId, cyclicPredecessors.get(conflictId));
         this.gatherConflictItems(node, state);
         state.finish();
         if (!state.items.isEmpty()) {
            ConflictResolver.ConflictContext ctx = state.conflictCtx;
            state.versionSelector.selectVersion(ctx);
            if (ctx.winner == null) {
               throw new RepositoryException("conflict resolver did not select winner among " + state.items);
            }

            DependencyNode winner = ctx.winner.node;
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
            DependencyNode winner = state.conflictCtx.winner.node;
            state.prepare(state, null);
            this.gatherConflictItems(winner, state);
         }
      }

      if (stats != null) {
         long time2 = System.nanoTime();
         stats.put("ConflictResolver.totalTime", time2 - time1);
         stats.put("ConflictResolver.conflictItemCount", state.totalConflictItems);
      }

      return node;
   }

   private boolean gatherConflictItems(DependencyNode node, ConflictResolver.State state) throws RepositoryException {
      Object conflictId = state.conflictIds.get(node);
      if (state.currentId.equals(conflictId)) {
         state.add(node);
      } else {
         if (state.loser(node, conflictId)) {
            return false;
         }

         if (state.push(node, conflictId)) {
            Iterator<DependencyNode> it = node.getChildren().iterator();

            while (it.hasNext()) {
               DependencyNode child = it.next();
               if (!this.gatherConflictItems(child, state)) {
                  it.remove();
               }
            }

            state.pop();
         }
      }

      return true;
   }

   private static void removeLosers(ConflictResolver.State state) {
      ConflictResolver.ConflictItem winner = state.conflictCtx.winner;
      String winnerArtifactId = ArtifactIdUtils.toId(winner.node.getArtifact());
      List<DependencyNode> previousParent = null;
      ListIterator<DependencyNode> childIt = null;
      HashSet<String> toRemoveIds = new HashSet<>();

      for (ConflictResolver.ConflictItem item : state.items) {
         if (item != winner) {
            if (item.parent != previousParent) {
               childIt = item.parent.listIterator();
               previousParent = item.parent;
            }

            while (childIt.hasNext()) {
               DependencyNode child = childIt.next();
               if (child == item.node) {
                  if (ConflictResolver.Verbosity.NONE == state.verbosity) {
                     childIt.remove();
                  } else {
                     if (ConflictResolver.Verbosity.STANDARD == state.verbosity) {
                        String childArtifactId = ArtifactIdUtils.toId(child.getArtifact());
                        if (!Objects.equals(winnerArtifactId, childArtifactId)) {
                           toRemoveIds.add(childArtifactId);
                        }
                     }

                     DependencyNode loser = new DefaultDependencyNode(child);
                     loser.setData("conflict.winner", winner.node);
                     loser.setData("conflict.originalScope", loser.getDependency().getScope());
                     loser.setData("conflict.originalOptionality", loser.getDependency().isOptional());
                     loser.setScope(item.getScopes().iterator().next());
                     loser.setChildren(Collections.emptyList());
                     childIt.set(loser);
                     item.node = loser;
                  }
                  break;
               }
            }
         }
      }

      if (ConflictResolver.Verbosity.STANDARD == state.verbosity && !toRemoveIds.isEmpty()) {
         previousParent = null;

         for (ConflictResolver.ConflictItem item : state.items) {
            if (item != winner) {
               if (item.parent != previousParent) {
                  childIt = item.parent.listIterator();
                  previousParent = item.parent;
               }

               while (childIt.hasNext()) {
                  DependencyNode child = childIt.next();
                  if (child == item.node) {
                     String childArtifactId = ArtifactIdUtils.toId(child.getArtifact());
                     if (toRemoveIds.contains(childArtifactId) && relatedSiblingsCount(child.getArtifact(), item.parent) > 1L) {
                        childIt.remove();
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   private static long relatedSiblingsCount(Artifact artifact, List<DependencyNode> parent) {
      String ga = artifact.getGroupId() + ":" + artifact.getArtifactId();
      return parent.stream().map(DependencyNode::getArtifact).filter(a -> ga.equals(a.getGroupId() + ":" + a.getArtifactId())).count();
   }

   public static final class ConflictContext {
      final DependencyNode root;
      final Map<?, ?> conflictIds;
      final Collection<ConflictResolver.ConflictItem> items;
      Object conflictId;
      ConflictResolver.ConflictItem winner;
      String scope;
      Boolean optional;

      ConflictContext(DependencyNode root, Map<?, ?> conflictIds, Collection<ConflictResolver.ConflictItem> items) {
         this.root = root;
         this.conflictIds = conflictIds;
         this.items = Collections.unmodifiableCollection(items);
      }

      public ConflictContext(DependencyNode root, Object conflictId, Map<DependencyNode, Object> conflictIds, Collection<ConflictResolver.ConflictItem> items) {
         this(root, conflictIds, items);
         this.conflictId = conflictId;
      }

      public DependencyNode getRoot() {
         return this.root;
      }

      public boolean isIncluded(DependencyNode node) {
         return this.conflictId.equals(this.conflictIds.get(node));
      }

      public Collection<ConflictResolver.ConflictItem> getItems() {
         return this.items;
      }

      public ConflictResolver.ConflictItem getWinner() {
         return this.winner;
      }

      public void setWinner(ConflictResolver.ConflictItem winner) {
         this.winner = winner;
      }

      public String getScope() {
         return this.scope;
      }

      public void setScope(String scope) {
         this.scope = scope;
      }

      public Boolean getOptional() {
         return this.optional;
      }

      public void setOptional(Boolean optional) {
         this.optional = optional;
      }

      @Override
      public String toString() {
         return this.winner + " @ " + this.scope + " < " + this.items;
      }
   }

   public static final class ConflictItem {
      final List<DependencyNode> parent;
      final Artifact artifact;
      DependencyNode node;
      int depth;
      Object scopes;
      int optionalities;
      public static final int OPTIONAL_FALSE = 1;
      public static final int OPTIONAL_TRUE = 2;

      ConflictItem(DependencyNode parent, DependencyNode node, String scope, boolean optional) {
         if (parent != null) {
            this.parent = parent.getChildren();
            this.artifact = parent.getArtifact();
         } else {
            this.parent = null;
            this.artifact = null;
         }

         this.node = node;
         this.scopes = scope;
         this.optionalities = optional ? 2 : 1;
      }

      public ConflictItem(DependencyNode parent, DependencyNode node, int depth, int optionalities, String... scopes) {
         this.parent = parent != null ? parent.getChildren() : null;
         this.artifact = parent != null ? parent.getArtifact() : null;
         this.node = node;
         this.depth = depth;
         this.optionalities = optionalities;
         this.scopes = Arrays.asList(scopes);
      }

      public boolean isSibling(ConflictResolver.ConflictItem item) {
         return this.parent == item.parent;
      }

      public DependencyNode getNode() {
         return this.node;
      }

      public Dependency getDependency() {
         return this.node.getDependency();
      }

      public int getDepth() {
         return this.depth;
      }

      public Collection<String> getScopes() {
         return this.scopes instanceof String ? Collections.singleton((String)this.scopes) : (Collection)this.scopes;
      }

      void addScope(String scope) {
         if (this.scopes instanceof Collection) {
            ((Collection)this.scopes).add(scope);
         } else if (!this.scopes.equals(scope)) {
            Collection<Object> set = new HashSet<>();
            set.add(this.scopes);
            set.add(scope);
            this.scopes = set;
         }
      }

      public int getOptionalities() {
         return this.optionalities;
      }

      void addOptional(boolean optional) {
         this.optionalities |= optional ? 2 : 1;
      }

      @Override
      public String toString() {
         return this.node + " @ " + this.depth + " < " + this.artifact;
      }
   }

   static final class NodeInfo {
      int minDepth;
      Object derivedScopes;
      int derivedOptionalities;
      List<ConflictResolver.ConflictItem> children;
      static final int CHANGE_SCOPE = 1;
      static final int CHANGE_OPTIONAL = 2;
      private static final int OPT_FALSE = 1;
      private static final int OPT_TRUE = 2;

      NodeInfo(int depth, String derivedScope, boolean optional) {
         this.minDepth = depth;
         this.derivedScopes = derivedScope;
         this.derivedOptionalities = optional ? 2 : 1;
      }

      int update(int depth, String derivedScope, boolean optional) {
         if (depth < this.minDepth) {
            this.minDepth = depth;
         }

         int changes;
         if (this.derivedScopes.equals(derivedScope)) {
            changes = 0;
         } else if (this.derivedScopes instanceof Collection) {
            changes = ((Collection)this.derivedScopes).add(derivedScope) ? 1 : 0;
         } else {
            Collection<String> scopes = new HashSet<>();
            scopes.add((String)this.derivedScopes);
            scopes.add(derivedScope);
            this.derivedScopes = scopes;
            changes = 1;
         }

         int bit = optional ? 2 : 1;
         if ((this.derivedOptionalities & bit) == 0) {
            this.derivedOptionalities |= bit;
            changes |= 2;
         }

         return changes;
      }

      void add(ConflictResolver.ConflictItem item) {
         if (this.children == null) {
            this.children = new ArrayList<>(1);
         }

         this.children.add(item);
      }
   }

   public abstract static class OptionalitySelector {
      public ConflictResolver.OptionalitySelector getInstance(DependencyNode root, DependencyGraphTransformationContext context) throws RepositoryException {
         return this;
      }

      public abstract void selectOptionality(ConflictResolver.ConflictContext var1) throws RepositoryException;
   }

   public static final class ScopeContext {
      String parentScope;
      String childScope;
      String derivedScope;

      public ScopeContext(String parentScope, String childScope) {
         this.parentScope = parentScope != null ? parentScope : "";
         this.derivedScope = childScope != null ? childScope : "";
         this.childScope = childScope != null ? childScope : "";
      }

      public String getParentScope() {
         return this.parentScope;
      }

      public String getChildScope() {
         return this.childScope;
      }

      public String getDerivedScope() {
         return this.derivedScope;
      }

      public void setDerivedScope(String derivedScope) {
         this.derivedScope = derivedScope != null ? derivedScope : "";
      }
   }

   public abstract static class ScopeDeriver {
      public ConflictResolver.ScopeDeriver getInstance(DependencyNode root, DependencyGraphTransformationContext context) throws RepositoryException {
         return this;
      }

      public abstract void deriveScope(ConflictResolver.ScopeContext var1) throws RepositoryException;
   }

   public abstract static class ScopeSelector {
      public ConflictResolver.ScopeSelector getInstance(DependencyNode root, DependencyGraphTransformationContext context) throws RepositoryException {
         return this;
      }

      public abstract void selectScope(ConflictResolver.ConflictContext var1) throws RepositoryException;
   }

   final class State {
      Object currentId;
      int totalConflictItems;
      final ConflictResolver.Verbosity verbosity;
      final Map<Object, DependencyNode> resolvedIds;
      final Collection<Object> potentialAncestorIds;
      final Map<?, ?> conflictIds;
      final List<ConflictResolver.ConflictItem> items;
      final Map<List<DependencyNode>, ConflictResolver.NodeInfo> infos;
      final Map<List<DependencyNode>, Object> stack;
      final List<DependencyNode> parentNodes;
      final List<String> parentScopes;
      final List<Boolean> parentOptionals;
      final List<ConflictResolver.NodeInfo> parentInfos;
      final ConflictResolver.ConflictContext conflictCtx;
      final ConflictResolver.ScopeContext scopeCtx;
      final ConflictResolver.VersionSelector versionSelector;
      final ConflictResolver.ScopeSelector scopeSelector;
      final ConflictResolver.ScopeDeriver scopeDeriver;
      final ConflictResolver.OptionalitySelector optionalitySelector;

      State(DependencyNode root, Map<?, ?> conflictIds, int conflictIdCount, DependencyGraphTransformationContext context) throws RepositoryException {
         this.conflictIds = conflictIds;
         this.verbosity = ConflictResolver.getVerbosity(context.getSession());
         this.potentialAncestorIds = new HashSet<>(conflictIdCount * 2);
         this.resolvedIds = new HashMap<>(conflictIdCount * 2);
         this.items = new ArrayList<>(256);
         this.infos = new IdentityHashMap<>(64);
         this.stack = new IdentityHashMap<>(64);
         this.parentNodes = new ArrayList<>(64);
         this.parentScopes = new ArrayList<>(64);
         this.parentOptionals = new ArrayList<>(64);
         this.parentInfos = new ArrayList<>(64);
         this.conflictCtx = new ConflictResolver.ConflictContext(root, conflictIds, this.items);
         this.scopeCtx = new ConflictResolver.ScopeContext(null, null);
         this.versionSelector = ConflictResolver.this.versionSelector.getInstance(root, context);
         this.scopeSelector = ConflictResolver.this.scopeSelector.getInstance(root, context);
         this.scopeDeriver = ConflictResolver.this.scopeDeriver.getInstance(root, context);
         this.optionalitySelector = ConflictResolver.this.optionalitySelector.getInstance(root, context);
      }

      void prepare(Object conflictId, Collection<Object> cyclicPredecessors) {
         this.currentId = conflictId;
         this.conflictCtx.conflictId = conflictId;
         this.conflictCtx.winner = null;
         this.conflictCtx.scope = null;
         this.conflictCtx.optional = null;
         this.items.clear();
         this.infos.clear();
         if (cyclicPredecessors != null) {
            this.potentialAncestorIds.addAll(cyclicPredecessors);
         }
      }

      void finish() {
         List<DependencyNode> previousParent = null;
         int previousDepth = 0;
         this.totalConflictItems = this.totalConflictItems + this.items.size();
         ListIterator<ConflictResolver.ConflictItem> iterator = this.items.listIterator(this.items.size());

         while (iterator.hasPrevious()) {
            ConflictResolver.ConflictItem item = iterator.previous();
            if (item.parent == previousParent) {
               item.depth = previousDepth;
            } else if (item.parent != null) {
               previousParent = item.parent;
               ConflictResolver.NodeInfo info = this.infos.get(previousParent);
               previousDepth = info.minDepth + 1;
               item.depth = previousDepth;
            }
         }

         this.potentialAncestorIds.add(this.currentId);
      }

      void winner() {
         this.resolvedIds.put(this.currentId, this.conflictCtx.winner != null ? this.conflictCtx.winner.node : null);
      }

      boolean loser(DependencyNode node, Object conflictId) {
         DependencyNode winner = this.resolvedIds.get(conflictId);
         return winner != null && winner != node;
      }

      boolean push(DependencyNode node, Object conflictId) throws RepositoryException {
         if (conflictId == null) {
            if (node.getDependency() != null) {
               if (node.getData().get("conflict.winner") != null) {
                  return false;
               }

               throw new RepositoryException("missing conflict id for node " + node);
            }
         } else if (!this.potentialAncestorIds.contains(conflictId)) {
            return false;
         }

         List<DependencyNode> graphNode = node.getChildren();
         if (this.stack.put(graphNode, Boolean.TRUE) != null) {
            return false;
         }

         int depth = this.depth();
         String scope = this.deriveScope(node, conflictId);
         boolean optional = this.deriveOptional(node, conflictId);
         ConflictResolver.NodeInfo info = this.infos.get(graphNode);
         if (info == null) {
            info = new ConflictResolver.NodeInfo(depth, scope, optional);
            this.infos.put(graphNode, info);
            this.parentInfos.add(info);
            this.parentNodes.add(node);
            this.parentScopes.add(scope);
            this.parentOptionals.add(optional);
         } else {
            int changes = info.update(depth, scope, optional);
            if (changes == 0) {
               this.stack.remove(graphNode);
               return false;
            }

            this.parentInfos.add(null);
            this.parentNodes.add(node);
            this.parentScopes.add(scope);
            this.parentOptionals.add(optional);
            if (info.children != null) {
               if ((changes & 1) != 0) {
                  ListIterator<ConflictResolver.ConflictItem> itemIterator = info.children.listIterator(info.children.size());

                  while (itemIterator.hasPrevious()) {
                     ConflictResolver.ConflictItem item = itemIterator.previous();
                     String childScope = this.deriveScope(item.node, null);
                     item.addScope(childScope);
                  }
               }

               if ((changes & 2) != 0) {
                  ListIterator<ConflictResolver.ConflictItem> itemIterator = info.children.listIterator(info.children.size());

                  while (itemIterator.hasPrevious()) {
                     ConflictResolver.ConflictItem item = itemIterator.previous();
                     boolean childOptional = this.deriveOptional(item.node, null);
                     item.addOptional(childOptional);
                  }
               }
            }
         }

         return true;
      }

      void pop() {
         int last = this.parentInfos.size() - 1;
         this.parentInfos.remove(last);
         this.parentScopes.remove(last);
         this.parentOptionals.remove(last);
         DependencyNode node = this.parentNodes.remove(last);
         this.stack.remove(node.getChildren());
      }

      void add(DependencyNode node) throws RepositoryException {
         DependencyNode parent = this.parent();
         if (parent == null) {
            ConflictResolver.ConflictItem item = this.newConflictItem(parent, node);
            this.items.add(item);
         } else {
            ConflictResolver.NodeInfo info = this.parentInfos.get(this.parentInfos.size() - 1);
            if (info != null) {
               ConflictResolver.ConflictItem item = this.newConflictItem(parent, node);
               info.add(item);
               this.items.add(item);
            }
         }
      }

      private ConflictResolver.ConflictItem newConflictItem(DependencyNode parent, DependencyNode node) throws RepositoryException {
         return new ConflictResolver.ConflictItem(parent, node, this.deriveScope(node, null), this.deriveOptional(node, null));
      }

      private int depth() {
         return this.parentNodes.size();
      }

      private DependencyNode parent() {
         int size = this.parentNodes.size();
         return size <= 0 ? null : this.parentNodes.get(size - 1);
      }

      private String deriveScope(DependencyNode node, Object conflictId) throws RepositoryException {
         if ((node.getManagedBits() & 2) == 0 && (conflictId == null || !this.resolvedIds.containsKey(conflictId))) {
            int depth = this.parentNodes.size();
            this.scopes(depth, node.getDependency());
            if (depth > 0) {
               this.scopeDeriver.deriveScope(this.scopeCtx);
            }

            return this.scopeCtx.derivedScope;
         } else {
            return this.scope(node.getDependency());
         }
      }

      private void scopes(int parent, Dependency child) {
         this.scopeCtx.parentScope = parent > 0 ? this.parentScopes.get(parent - 1) : null;
         this.scopeCtx.derivedScope = this.scope(child);
         this.scopeCtx.childScope = this.scope(child);
      }

      private String scope(Dependency dependency) {
         return dependency != null ? dependency.getScope() : null;
      }

      private boolean deriveOptional(DependencyNode node, Object conflictId) {
         Dependency dep = node.getDependency();
         boolean optional = dep != null && dep.isOptional();
         if (!optional && (node.getManagedBits() & 4) == 0 && (conflictId == null || !this.resolvedIds.containsKey(conflictId))) {
            int depth = this.parentNodes.size();
            return depth > 0 ? this.parentOptionals.get(depth - 1) : false;
         } else {
            return optional;
         }
      }
   }

   public enum Verbosity {
      NONE,
      STANDARD,
      FULL;
   }

   public abstract static class VersionSelector {
      public ConflictResolver.VersionSelector getInstance(DependencyNode root, DependencyGraphTransformationContext context) throws RepositoryException {
         return this;
      }

      public abstract void selectVersion(ConflictResolver.ConflictContext var1) throws RepositoryException;
   }
}
