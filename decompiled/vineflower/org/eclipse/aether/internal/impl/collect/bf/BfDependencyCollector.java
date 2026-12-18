package org.eclipse.aether.internal.impl.collect.bf;

import java.io.Closeable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.ArtifactType;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.collection.DependencyTraverser;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.graph.DefaultDependencyNode;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.impl.ArtifactDescriptorReader;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.internal.impl.collect.DataPool;
import org.eclipse.aether.internal.impl.collect.DefaultDependencyCollectionContext;
import org.eclipse.aether.internal.impl.collect.DefaultDependencyCycle;
import org.eclipse.aether.internal.impl.collect.DefaultVersionFilterContext;
import org.eclipse.aether.internal.impl.collect.DependencyCollectorDelegate;
import org.eclipse.aether.internal.impl.collect.PremanagedDependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.util.artifact.ArtifactIdUtils;
import org.eclipse.aether.util.concurrency.ExecutorUtils;
import org.eclipse.aether.version.Version;

@Singleton
@Named("bf")
public class BfDependencyCollector extends DependencyCollectorDelegate implements Service {
   public static final String NAME = "bf";
   static final String CONFIG_PROP_SKIPPER = "aether.dependencyCollector.bf.skipper";
   static final boolean CONFIG_PROP_SKIPPER_DEFAULT = true;
   static final String CONFIG_PROP_THREADS = "aether.dependencyCollector.bf.threads";

   @Deprecated
   public BfDependencyCollector() {
   }

   @Inject
   public BfDependencyCollector(
      RemoteRepositoryManager remoteRepositoryManager, ArtifactDescriptorReader artifactDescriptorReader, VersionRangeResolver versionRangeResolver
   ) {
      super(remoteRepositoryManager, artifactDescriptorReader, versionRangeResolver);
   }

   @Override
   protected void doCollectDependencies(
      RepositorySystemSession session,
      RequestTrace trace,
      DataPool pool,
      DefaultDependencyCollectionContext context,
      DefaultVersionFilterContext versionContext,
      CollectRequest request,
      DependencyNode node,
      List<RemoteRepository> repositories,
      List<Dependency> dependencies,
      List<Dependency> managedDependencies,
      DependencyCollectorDelegate.Results results
   ) {
      boolean useSkip = ConfigUtils.getBoolean(session, true, "aether.dependencyCollector.bf.skipper");
      int nThreads = ExecutorUtils.threadCount(session, 5, "aether.dependencyCollector.bf.threads", "maven.artifact.threads");
      this.logger.debug("Using thread pool with {} threads to resolve descriptors.", nThreads);
      if (useSkip) {
         this.logger.debug("Collector skip mode enabled");
      }

      DependencyResolutionSkipper skipper = useSkip ? DependencyResolutionSkipper.defaultSkipper() : DependencyResolutionSkipper.neverSkipper();

      try {
         BfDependencyCollector.ParallelDescriptorResolver parallelDescriptorResolver = new BfDependencyCollector.ParallelDescriptorResolver(nThreads);

         try {
            BfDependencyCollector.Args args = new BfDependencyCollector.Args(
               session, pool, context, versionContext, request, skipper, parallelDescriptorResolver
            );
            DependencySelector rootDepSelector = session.getDependencySelector() != null ? session.getDependencySelector().deriveChildSelector(context) : null;
            DependencyManager rootDepManager = session.getDependencyManager() != null ? session.getDependencyManager().deriveChildManager(context) : null;
            DependencyTraverser rootDepTraverser = session.getDependencyTraverser() != null
               ? session.getDependencyTraverser().deriveChildTraverser(context)
               : null;
            VersionFilter rootVerFilter = session.getVersionFilter() != null ? session.getVersionFilter().deriveChildFilter(context) : null;
            List<DependencyNode> parents = Collections.singletonList(node);

            for (Dependency dependency : dependencies) {
               RequestTrace childTrace = this.collectStepTrace(trace, args.request.getRequestContext(), parents, dependency);
               DependencyProcessingContext processingContext = new DependencyProcessingContext(
                  rootDepSelector,
                  rootDepManager,
                  rootDepTraverser,
                  rootVerFilter,
                  childTrace,
                  repositories,
                  managedDependencies,
                  parents,
                  dependency,
                  PremanagedDependency.create(rootDepManager, dependency, false, args.premanagedState)
               );
               if (!this.filter(processingContext)) {
                  processingContext.withDependency(processingContext.premanagedDependency.getManagedDependency());
                  this.resolveArtifactDescriptorAsync(args, processingContext, results);
                  args.dependencyProcessingQueue.add(processingContext);
               }
            }

            while (!args.dependencyProcessingQueue.isEmpty()) {
               this.processDependency(args, results, args.dependencyProcessingQueue.remove(), Collections.emptyList(), false);
            }
         } catch (Throwable var28) {
            try {
               parallelDescriptorResolver.close();
            } catch (Throwable var27) {
               var28.addSuppressed(var27);
            }

            throw var28;
         }

         parallelDescriptorResolver.close();
      } catch (Throwable var29) {
         if (skipper != null) {
            try {
               skipper.close();
            } catch (Throwable var26) {
               var29.addSuppressed(var26);
            }
         }

         throw var29;
      }

      if (skipper != null) {
         skipper.close();
      }
   }

   private void processDependency(
      BfDependencyCollector.Args args,
      DependencyCollectorDelegate.Results results,
      DependencyProcessingContext context,
      List<Artifact> relocations,
      boolean disableVersionManagement
   ) {
      Dependency dependency = context.dependency;
      PremanagedDependency preManaged = context.premanagedDependency;
      boolean noDescriptor = isLackingDescriptor(dependency.getArtifact());
      boolean traverse = !noDescriptor && (context.depTraverser == null || context.depTraverser.traverseDependency(dependency));
      Future<BfDependencyCollector.DescriptorResolutionResult> resolutionResultFuture = args.resolver.find(dependency.getArtifact());

      BfDependencyCollector.DescriptorResolutionResult resolutionResult;
      VersionRangeResult rangeResult;
      try {
         resolutionResult = resolutionResultFuture.get();
         rangeResult = resolutionResult.rangeResult;
      } catch (Exception e) {
         results.addException(dependency, e, context.parents);
         return;
      }

      for (Version version : resolutionResult.descriptors.keySet()) {
         Artifact originalArtifact = dependency.getArtifact().setVersion(version.toString());
         Dependency d = dependency.setArtifact(originalArtifact);
         ArtifactDescriptorResult descriptorResult = resolutionResult.descriptors.get(version);
         if (descriptorResult != null) {
            d = d.setArtifact(descriptorResult.getArtifact());
            int cycleEntry = DefaultDependencyCycle.find(context.parents, d.getArtifact());
            if (cycleEntry >= 0) {
               results.addCycle(context.parents, cycleEntry, d);
               DependencyNode cycleNode = context.parents.get(cycleEntry);
               if (cycleNode.getDependency() != null) {
                  DefaultDependencyNode child = createDependencyNode(relocations, preManaged, rangeResult, version, d, descriptorResult, cycleNode);
                  context.getParent().getChildren().add(child);
                  continue;
               }
            }

            if (!descriptorResult.getRelocations().isEmpty()) {
               boolean disableVersionManagementSubsequently = originalArtifact.getGroupId().equals(d.getArtifact().getGroupId())
                  && originalArtifact.getArtifactId().equals(d.getArtifact().getArtifactId());
               PremanagedDependency premanagedDependency = PremanagedDependency.create(
                  context.depManager, d, disableVersionManagementSubsequently, args.premanagedState
               );
               DependencyProcessingContext relocatedContext = new DependencyProcessingContext(
                  context.depSelector,
                  context.depManager,
                  context.depTraverser,
                  context.verFilter,
                  context.trace,
                  context.repositories,
                  descriptorResult.getManagedDependencies(),
                  context.parents,
                  d,
                  premanagedDependency
               );
               if (!this.filter(relocatedContext)) {
                  relocatedContext.withDependency(premanagedDependency.getManagedDependency());
                  this.resolveArtifactDescriptorAsync(args, relocatedContext, results);
                  this.processDependency(args, results, relocatedContext, descriptorResult.getRelocations(), disableVersionManagementSubsequently);
               }

               return;
            }

            d = args.pool.intern(d.setArtifact(args.pool.intern(d.getArtifact())));
            List<RemoteRepository> repos = getRemoteRepositories(rangeResult.getRepository(version), context.repositories);
            DefaultDependencyNode child = createDependencyNode(
               relocations, preManaged, rangeResult, version, d, descriptorResult.getAliases(), repos, args.request.getRequestContext()
            );
            context.getParent().getChildren().add(child);
            boolean recurse = traverse && !descriptorResult.getDependencies().isEmpty();
            DependencyProcessingContext parentContext = context.withDependency(d);
            if (recurse) {
               this.doRecurse(args, parentContext, descriptorResult, child, results, disableVersionManagement);
            } else if (!args.skipper.skipResolution(child, parentContext.parents)) {
               List<DependencyNode> parents = new ArrayList<>(parentContext.parents.size() + 1);
               parents.addAll(parentContext.parents);
               parents.add(child);
               args.skipper.cache(child, parents);
            }
         } else {
            List<RemoteRepository> repos = getRemoteRepositories(rangeResult.getRepository(version), context.repositories);
            DefaultDependencyNode child = createDependencyNode(relocations, preManaged, rangeResult, version, d, null, repos, args.request.getRequestContext());
            context.getParent().getChildren().add(child);
         }
      }
   }

   private void doRecurse(
      BfDependencyCollector.Args args,
      DependencyProcessingContext parentContext,
      ArtifactDescriptorResult descriptorResult,
      DefaultDependencyNode child,
      DependencyCollectorDelegate.Results results,
      boolean disableVersionManagement
   ) {
      DefaultDependencyCollectionContext context = args.collectionContext;
      context.set(parentContext.dependency, descriptorResult.getManagedDependencies());
      DependencySelector childSelector = parentContext.depSelector != null ? parentContext.depSelector.deriveChildSelector(context) : null;
      DependencyManager childManager = parentContext.depManager != null ? parentContext.depManager.deriveChildManager(context) : null;
      DependencyTraverser childTraverser = parentContext.depTraverser != null ? parentContext.depTraverser.deriveChildTraverser(context) : null;
      VersionFilter childFilter = parentContext.verFilter != null ? parentContext.verFilter.deriveChildFilter(context) : null;
      List<RemoteRepository> childRepos = args.ignoreRepos
         ? parentContext.repositories
         : this.remoteRepositoryManager.aggregateRepositories(args.session, parentContext.repositories, descriptorResult.getRepositories(), true);
      Object key = args.pool.toKey(parentContext.dependency.getArtifact(), childRepos, childSelector, childManager, childTraverser, childFilter);
      List<DependencyNode> children = args.pool.getChildren(key);
      if (children == null) {
         boolean skipResolution = args.skipper.skipResolution(child, parentContext.parents);
         if (!skipResolution) {
            List<DependencyNode> parents = new ArrayList<>(parentContext.parents.size() + 1);
            parents.addAll(parentContext.parents);
            parents.add(child);

            for (Dependency dependency : descriptorResult.getDependencies()) {
               RequestTrace childTrace = this.collectStepTrace(parentContext.trace, args.request.getRequestContext(), parents, dependency);
               PremanagedDependency premanagedDependency = PremanagedDependency.create(childManager, dependency, disableVersionManagement, args.premanagedState);
               DependencyProcessingContext processingContext = new DependencyProcessingContext(
                  childSelector,
                  childManager,
                  childTraverser,
                  childFilter,
                  childTrace,
                  childRepos,
                  descriptorResult.getManagedDependencies(),
                  parents,
                  dependency,
                  premanagedDependency
               );
               if (!this.filter(processingContext)) {
                  processingContext.withDependency(processingContext.premanagedDependency.getManagedDependency());
                  this.resolveArtifactDescriptorAsync(args, processingContext, results);
                  args.dependencyProcessingQueue.add(processingContext);
               }
            }

            args.pool.putChildren(key, child.getChildren());
            args.skipper.cache(child, parents);
         }
      } else {
         child.setChildren(children);
      }
   }

   private boolean filter(DependencyProcessingContext context) {
      return context.depSelector != null && !context.depSelector.selectDependency(context.dependency);
   }

   private void resolveArtifactDescriptorAsync(
      BfDependencyCollector.Args args, DependencyProcessingContext context, DependencyCollectorDelegate.Results results
   ) {
      Dependency dependency = context.dependency;
      args.resolver
         .resolveDescriptors(
            dependency.getArtifact(),
            () -> {
               VersionRangeRequest rangeRequest = createVersionRangeRequest(args.request.getRequestContext(), context.trace, context.repositories, dependency);
               VersionRangeResult rangeResult = this.cachedResolveRangeResult(rangeRequest, args.pool, args.session);
               List<? extends Version> versions = filterVersions(dependency, rangeResult, context.verFilter, args.versionContext);
               Collections.reverse(versions);
               Map<Version, ArtifactDescriptorResult> descriptors = new ConcurrentHashMap<>(versions.size());
               Stream<? extends Version> stream = versions.size() > 1 ? versions.parallelStream() : versions.stream();
               stream.forEach(
                  version -> Optional.ofNullable(this.resolveDescriptorForVersion(args, context, results, dependency, version))
                     .ifPresent(r -> descriptors.put(version, r))
               );
               BfDependencyCollector.DescriptorResolutionResult resolutionResult = new BfDependencyCollector.DescriptorResolutionResult(
                  dependency.getArtifact(), rangeResult
               );
               versions.forEach(version -> resolutionResult.descriptors.put(version, descriptors.get(version)));
               resolutionResult.flatten().forEach(dr -> args.resolver.cacheVersionRangeDescriptor(dr.artifact, dr));
               return resolutionResult;
            }
         );
   }

   private ArtifactDescriptorResult resolveDescriptorForVersion(
      BfDependencyCollector.Args args, DependencyProcessingContext context, DependencyCollectorDelegate.Results results, Dependency dependency, Version version
   ) {
      Artifact original = dependency.getArtifact();
      Artifact newArtifact = new DefaultArtifact(
         original.getGroupId(),
         original.getArtifactId(),
         original.getClassifier(),
         original.getExtension(),
         version.toString(),
         original.getProperties(),
         (ArtifactType)null
      );
      Dependency newDependency = new Dependency(newArtifact, dependency.getScope(), dependency.isOptional(), dependency.getExclusions());
      DependencyProcessingContext newContext = context.copy();
      ArtifactDescriptorRequest descriptorRequest = createArtifactDescriptorRequest(
         args.request.getRequestContext(), context.trace, newContext.repositories, newDependency
      );
      return isLackingDescriptor(newArtifact)
         ? new ArtifactDescriptorResult(descriptorRequest)
         : this.resolveCachedArtifactDescriptor(args.pool, descriptorRequest, args.session, newContext.withDependency(newDependency), results);
   }

   private ArtifactDescriptorResult resolveCachedArtifactDescriptor(
      DataPool pool,
      ArtifactDescriptorRequest descriptorRequest,
      RepositorySystemSession session,
      DependencyProcessingContext context,
      DependencyCollectorDelegate.Results results
   ) {
      Object key = pool.toKey(descriptorRequest);
      ArtifactDescriptorResult descriptorResult = pool.getDescriptor(key, descriptorRequest);
      if (descriptorResult == null) {
         try {
            descriptorResult = this.descriptorReader.readArtifactDescriptor(session, descriptorRequest);
            pool.putDescriptor(key, descriptorResult);
         } catch (ArtifactDescriptorException e) {
            results.addException(context.dependency, e, context.parents);
            pool.putDescriptor(key, e);
            return null;
         }
      } else if (descriptorResult == DataPool.NO_DESCRIPTOR) {
         return null;
      }

      return descriptorResult;
   }

   static class Args {
      final RepositorySystemSession session;
      final boolean ignoreRepos;
      final boolean premanagedState;
      final DataPool pool;
      final Queue<DependencyProcessingContext> dependencyProcessingQueue = new ArrayDeque<>(128);
      final DefaultDependencyCollectionContext collectionContext;
      final DefaultVersionFilterContext versionContext;
      final CollectRequest request;
      final DependencyResolutionSkipper skipper;
      final BfDependencyCollector.ParallelDescriptorResolver resolver;

      Args(
         RepositorySystemSession session,
         DataPool pool,
         DefaultDependencyCollectionContext collectionContext,
         DefaultVersionFilterContext versionContext,
         CollectRequest request,
         DependencyResolutionSkipper skipper,
         BfDependencyCollector.ParallelDescriptorResolver resolver
      ) {
         this.session = session;
         this.request = request;
         this.ignoreRepos = session.isIgnoreArtifactDescriptorRepositories();
         this.premanagedState = ConfigUtils.getBoolean(session, false, "aether.dependencyManager.verbose");
         this.pool = pool;
         this.collectionContext = collectionContext;
         this.versionContext = versionContext;
         this.skipper = skipper;
         this.resolver = resolver;
      }
   }

   static class DescriptorResolutionResult {
      Artifact artifact;
      VersionRangeResult rangeResult;
      Map<Version, ArtifactDescriptorResult> descriptors;

      DescriptorResolutionResult(Artifact artifact, VersionRangeResult rangeResult) {
         this.artifact = artifact;
         this.rangeResult = rangeResult;
         this.descriptors = new LinkedHashMap<>(rangeResult.getVersions().size());
      }

      DescriptorResolutionResult(VersionRangeResult rangeResult, Version version, ArtifactDescriptorResult descriptor) {
         this(descriptor.getRequest().getArtifact(), rangeResult);
         this.descriptors.put(version, descriptor);
      }

      List<BfDependencyCollector.DescriptorResolutionResult> flatten() {
         return this.descriptors.size() > 1
            ? this.descriptors
               .entrySet()
               .stream()
               .map(e -> new BfDependencyCollector.DescriptorResolutionResult(this.rangeResult, e.getKey(), e.getValue()))
               .collect(Collectors.toList())
            : Collections.emptyList();
      }
   }

   static class DoneFuture<V> implements Future<V> {
      private final V v;

      DoneFuture(V v) {
         this.v = v;
      }

      @Override
      public boolean cancel(boolean mayInterruptIfRunning) {
         return false;
      }

      @Override
      public boolean isCancelled() {
         return false;
      }

      @Override
      public boolean isDone() {
         return true;
      }

      @Override
      public V get() throws InterruptedException, ExecutionException {
         return this.v;
      }

      @Override
      public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
         return this.v;
      }
   }

   static class ParallelDescriptorResolver implements Closeable {
      private final ExecutorService executorService;
      private final Map<String, Future<BfDependencyCollector.DescriptorResolutionResult>> results = new ConcurrentHashMap<>(256);

      ParallelDescriptorResolver(int threads) {
         this.executorService = ExecutorUtils.threadPool(threads, this.getClass().getSimpleName() + "-");
      }

      void resolveDescriptors(Artifact artifact, Callable<BfDependencyCollector.DescriptorResolutionResult> callable) {
         this.results.computeIfAbsent(ArtifactIdUtils.toId(artifact), key -> this.executorService.submit(callable));
      }

      void cacheVersionRangeDescriptor(Artifact artifact, BfDependencyCollector.DescriptorResolutionResult resolutionResult) {
         this.results.computeIfAbsent(ArtifactIdUtils.toId(artifact), key -> new BfDependencyCollector.DoneFuture<>(resolutionResult));
      }

      Future<BfDependencyCollector.DescriptorResolutionResult> find(Artifact artifact) {
         return this.results.get(ArtifactIdUtils.toId(artifact));
      }

      @Override
      public void close() {
         this.executorService.shutdown();
      }
   }
}
