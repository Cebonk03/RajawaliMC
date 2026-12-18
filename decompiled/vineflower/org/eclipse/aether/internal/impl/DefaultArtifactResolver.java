package org.eclipse.aether.internal.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositoryEvent.Builder;
import org.eclipse.aether.RepositoryEvent.EventType;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.impl.ArtifactResolver;
import org.eclipse.aether.impl.OfflineController;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.RepositoryConnectorProvider;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.impl.UpdateCheckManager;
import org.eclipse.aether.impl.VersionResolver;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.repository.LocalArtifactRegistration;
import org.eclipse.aether.repository.LocalArtifactRequest;
import org.eclipse.aether.repository.LocalArtifactResult;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.spi.connector.ArtifactDownload;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter.Result;
import org.eclipse.aether.spi.io.FileProcessor;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.spi.resolution.ArtifactResolverPostProcessor;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.transfer.ArtifactFilteredOutException;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import org.eclipse.aether.transfer.ArtifactTransferException;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.util.ConfigUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Named
public class DefaultArtifactResolver implements ArtifactResolver, Service {
   private static final String CONFIG_PROP_SNAPSHOT_NORMALIZATION = "aether.artifactResolver.snapshotNormalization";
   private static final String CONFIG_PROP_SIMPLE_LRM_INTEROP = "aether.artifactResolver.simpleLrmInterop";
   private static final Logger LOGGER = LoggerFactory.getLogger(DefaultArtifactResolver.class);
   private FileProcessor fileProcessor;
   private RepositoryEventDispatcher repositoryEventDispatcher;
   private VersionResolver versionResolver;
   private UpdateCheckManager updateCheckManager;
   private RepositoryConnectorProvider repositoryConnectorProvider;
   private RemoteRepositoryManager remoteRepositoryManager;
   private SyncContextFactory syncContextFactory;
   private OfflineController offlineController;
   private Map<String, ArtifactResolverPostProcessor> artifactResolverPostProcessors;
   private RemoteRepositoryFilterManager remoteRepositoryFilterManager;

   @Deprecated
   public DefaultArtifactResolver() {
   }

   @Inject
   public DefaultArtifactResolver(
      FileProcessor fileProcessor,
      RepositoryEventDispatcher repositoryEventDispatcher,
      VersionResolver versionResolver,
      UpdateCheckManager updateCheckManager,
      RepositoryConnectorProvider repositoryConnectorProvider,
      RemoteRepositoryManager remoteRepositoryManager,
      SyncContextFactory syncContextFactory,
      OfflineController offlineController,
      Map<String, ArtifactResolverPostProcessor> artifactResolverPostProcessors,
      RemoteRepositoryFilterManager remoteRepositoryFilterManager
   ) {
      this.setFileProcessor(fileProcessor);
      this.setRepositoryEventDispatcher(repositoryEventDispatcher);
      this.setVersionResolver(versionResolver);
      this.setUpdateCheckManager(updateCheckManager);
      this.setRepositoryConnectorProvider(repositoryConnectorProvider);
      this.setRemoteRepositoryManager(remoteRepositoryManager);
      this.setSyncContextFactory(syncContextFactory);
      this.setOfflineController(offlineController);
      this.setArtifactResolverPostProcessors(artifactResolverPostProcessors);
      this.setRemoteRepositoryFilterManager(remoteRepositoryFilterManager);
   }

   @Override
   public void initService(ServiceLocator locator) {
      this.setFileProcessor(locator.getService(FileProcessor.class));
      this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
      this.setVersionResolver(locator.getService(VersionResolver.class));
      this.setUpdateCheckManager(locator.getService(UpdateCheckManager.class));
      this.setRepositoryConnectorProvider(locator.getService(RepositoryConnectorProvider.class));
      this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
      this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
      this.setOfflineController(locator.getService(OfflineController.class));
      this.setArtifactResolverPostProcessors(Collections.emptyMap());
      this.setRemoteRepositoryFilterManager(locator.getService(RemoteRepositoryFilterManager.class));
   }

   @Deprecated
   public DefaultArtifactResolver setLoggerFactory(org.eclipse.aether.spi.log.LoggerFactory loggerFactory) {
      return this;
   }

   public DefaultArtifactResolver setFileProcessor(FileProcessor fileProcessor) {
      this.fileProcessor = Objects.requireNonNull(fileProcessor, "file processor cannot be null");
      return this;
   }

   public DefaultArtifactResolver setRepositoryEventDispatcher(RepositoryEventDispatcher repositoryEventDispatcher) {
      this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
      return this;
   }

   public DefaultArtifactResolver setVersionResolver(VersionResolver versionResolver) {
      this.versionResolver = Objects.requireNonNull(versionResolver, "version resolver cannot be null");
      return this;
   }

   public DefaultArtifactResolver setUpdateCheckManager(UpdateCheckManager updateCheckManager) {
      this.updateCheckManager = Objects.requireNonNull(updateCheckManager, "update check manager cannot be null");
      return this;
   }

   public DefaultArtifactResolver setRepositoryConnectorProvider(RepositoryConnectorProvider repositoryConnectorProvider) {
      this.repositoryConnectorProvider = Objects.requireNonNull(repositoryConnectorProvider, "repository connector provider cannot be null");
      return this;
   }

   public DefaultArtifactResolver setRemoteRepositoryManager(RemoteRepositoryManager remoteRepositoryManager) {
      this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
      return this;
   }

   public DefaultArtifactResolver setSyncContextFactory(SyncContextFactory syncContextFactory) {
      this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
      return this;
   }

   public DefaultArtifactResolver setOfflineController(OfflineController offlineController) {
      this.offlineController = Objects.requireNonNull(offlineController, "offline controller cannot be null");
      return this;
   }

   public DefaultArtifactResolver setArtifactResolverPostProcessors(Map<String, ArtifactResolverPostProcessor> artifactResolverPostProcessors) {
      this.artifactResolverPostProcessors = Objects.requireNonNull(artifactResolverPostProcessors, "artifact resolver post-processors cannot be null");
      return this;
   }

   public DefaultArtifactResolver setRemoteRepositoryFilterManager(RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
      this.remoteRepositoryFilterManager = Objects.requireNonNull(remoteRepositoryFilterManager, "remote repository filter manager cannot be null");
      return this;
   }

   @Override
   public ArtifactResult resolveArtifact(RepositorySystemSession session, ArtifactRequest request) throws ArtifactResolutionException {
      Objects.requireNonNull(session, "session cannot be null");
      Objects.requireNonNull(request, "request cannot be null");
      return this.resolveArtifacts(session, Collections.singleton(request)).get(0);
   }

   @Override
   public List<ArtifactResult> resolveArtifacts(RepositorySystemSession session, Collection<? extends ArtifactRequest> requests) throws ArtifactResolutionException {
      Objects.requireNonNull(session, "session cannot be null");
      Objects.requireNonNull(requests, "requests cannot be null");
      SyncContext shared = this.syncContextFactory.newInstance(session, true);

      List var12;
      try {
         SyncContext exclusive = this.syncContextFactory.newInstance(session, false);

         try {
            Collection<Artifact> artifacts = new ArrayList<>(requests.size());

            for (ArtifactRequest request : requests) {
               if (request.getArtifact().getProperty("localPath", null) == null) {
                  artifacts.add(request.getArtifact());
               }
            }

            var12 = this.resolve(shared, exclusive, artifacts, session, requests);
         } catch (Throwable var10) {
            if (exclusive != null) {
               try {
                  exclusive.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (exclusive != null) {
            exclusive.close();
         }
      } catch (Throwable var11) {
         if (shared != null) {
            try {
               shared.close();
            } catch (Throwable var8) {
               var11.addSuppressed(var8);
            }
         }

         throw var11;
      }

      if (shared != null) {
         shared.close();
      }

      return var12;
   }

   private List<ArtifactResult> resolve(
      SyncContext shared, SyncContext exclusive, Collection<Artifact> subjects, RepositorySystemSession session, Collection<? extends ArtifactRequest> requests
   ) throws ArtifactResolutionException {
      SyncContext current = shared;

      try {
         while (true) {
            current.acquire(subjects, null);
            boolean failures = false;
            List<ArtifactResult> results = new ArrayList<>(requests.size());
            boolean simpleLrmInterop = ConfigUtils.getBoolean(session, false, "aether.artifactResolver.simpleLrmInterop");
            LocalRepositoryManager lrm = session.getLocalRepositoryManager();
            WorkspaceReader workspace = session.getWorkspaceReader();
            List<DefaultArtifactResolver.ResolutionGroup> groups = new ArrayList<>();
            RemoteRepositoryFilter filter = this.remoteRepositoryFilterManager.getRemoteRepositoryFilter(session);

            label300:
            for (ArtifactRequest request : requests) {
               RequestTrace trace = RequestTrace.newChild(request.getTrace(), request);
               ArtifactResult result = new ArtifactResult(request);
               results.add(result);
               Artifact artifact = request.getArtifact();
               if (current == shared) {
                  this.artifactResolving(session, trace, artifact);
               }

               String localPath = artifact.getProperty("localPath", null);
               if (localPath != null) {
                  File file = new File(localPath);
                  if (!file.isFile()) {
                     failures = true;
                     result.addException(new ArtifactNotFoundException(artifact, null));
                  } else {
                     artifact = artifact.setFile(file);
                     result.setArtifact(artifact);
                     this.artifactResolved(session, trace, artifact, null, result.getExceptions());
                  }
               } else {
                  List<RemoteRepository> remoteRepositories = request.getRepositories();
                  List<RemoteRepository> filteredRemoteRepositories = new ArrayList<>(remoteRepositories);
                  if (filter != null) {
                     for (RemoteRepository repository : remoteRepositories) {
                        Result filterResult = filter.acceptArtifact(repository, artifact);
                        if (!filterResult.isAccepted()) {
                           result.addException(new ArtifactFilteredOutException(artifact, repository, filterResult.reasoning()));
                           filteredRemoteRepositories.remove(repository);
                        }
                     }
                  }

                  VersionResult versionResult;
                  try {
                     VersionRequest versionRequest = new VersionRequest(artifact, filteredRemoteRepositories, request.getRequestContext());
                     versionRequest.setTrace(trace);
                     versionResult = this.versionResolver.resolveVersion(session, versionRequest);
                  } catch (VersionResolutionException e) {
                     result.addException(e);
                     continue;
                  }

                  artifact = artifact.setVersion(versionResult.getVersion());
                  if (versionResult.getRepository() != null) {
                     if (versionResult.getRepository() instanceof RemoteRepository) {
                        filteredRemoteRepositories = Collections.singletonList((RemoteRepository)versionResult.getRepository());
                     } else {
                        filteredRemoteRepositories = Collections.emptyList();
                     }
                  }

                  if (workspace != null) {
                     File file = workspace.findArtifact(artifact);
                     if (file != null) {
                        artifact = artifact.setFile(file);
                        result.setArtifact(artifact);
                        result.setRepository(workspace.getRepository());
                        this.artifactResolved(session, trace, artifact, result.getRepository(), null);
                        continue;
                     }
                  }

                  LocalArtifactResult local = lrm.find(session, new LocalArtifactRequest(artifact, filteredRemoteRepositories, request.getRequestContext()));
                  result.setLocalArtifactResult(local);
                  boolean found = filter != null && local.isAvailable() || this.isLocallyInstalled(local, versionResult);
                  if (found) {
                     if (local.getRepository() != null) {
                        result.setRepository(local.getRepository());
                     } else {
                        result.setRepository(lrm.getRepository());
                     }

                     try {
                        artifact = artifact.setFile(this.getFile(session, artifact, local.getFile()));
                        result.setArtifact(artifact);
                        this.artifactResolved(session, trace, artifact, result.getRepository(), null);
                     } catch (ArtifactTransferException e) {
                        result.addException(e);
                     }

                     if (filter == null && simpleLrmInterop && !local.isAvailable()) {
                        lrm.add(session, new LocalArtifactRegistration(artifact));
                     }
                  } else {
                     if (local.getFile() != null) {
                        LOGGER.info(
                           "Artifact {} is present in the local repository, but cached from a remote repository ID that is unavailable in current build context, verifying that is downloadable from {}",
                           artifact,
                           remoteRepositories
                        );
                     }

                     LOGGER.debug("Resolving artifact {} from {}", artifact, remoteRepositories);
                     AtomicBoolean resolved = new AtomicBoolean(false);
                     Iterator<DefaultArtifactResolver.ResolutionGroup> groupIt = groups.iterator();
                     Iterator var27 = filteredRemoteRepositories.iterator();

                     while (true) {
                        RemoteRepository repo;
                        while (true) {
                           if (!var27.hasNext()) {
                              continue label300;
                           }

                           repo = (RemoteRepository)var27.next();
                           if (repo.getPolicy(artifact.isSnapshot()).isEnabled()) {
                              try {
                                 Utils.checkOffline(session, this.offlineController, repo);
                                 break;
                              } catch (RepositoryOfflineException e) {
                                 Exception exception = new ArtifactNotFoundException(
                                    artifact,
                                    repo,
                                    "Cannot access "
                                       + repo.getId()
                                       + " ("
                                       + repo.getUrl()
                                       + ") in offline mode and the artifact "
                                       + artifact
                                       + " has not been downloaded from it before.",
                                    e
                                 );
                                 result.addException(exception);
                              }
                           }
                        }

                        DefaultArtifactResolver.ResolutionGroup group = null;

                        while (groupIt.hasNext()) {
                           DefaultArtifactResolver.ResolutionGroup t = groupIt.next();
                           if (t.matches(repo)) {
                              group = t;
                              break;
                           }
                        }

                        if (group == null) {
                           group = new DefaultArtifactResolver.ResolutionGroup(repo);
                           groups.add(group);
                           groupIt = Collections.emptyIterator();
                        }

                        group.items.add(new DefaultArtifactResolver.ResolutionItem(trace, artifact, resolved, result, local, repo));
                     }
                  }
               }
            }

            if (groups.isEmpty() || current != shared) {
               for (DefaultArtifactResolver.ResolutionGroup group : groups) {
                  this.performDownloads(session, group);
               }

               for (ArtifactResolverPostProcessor artifactResolverPostProcessor : this.artifactResolverPostProcessors.values()) {
                  artifactResolverPostProcessor.postProcess(session, results);
               }

               for (ArtifactResult result : results) {
                  ArtifactRequest request = result.getRequest();
                  Artifact artifact = result.getArtifact();
                  if (artifact == null || artifact.getFile() == null) {
                     failures = true;
                     if (result.getExceptions().isEmpty()) {
                        Exception exception = new ArtifactNotFoundException(request.getArtifact(), null);
                        result.addException(exception);
                     }

                     RequestTrace trace = RequestTrace.newChild(request.getTrace(), request);
                     this.artifactResolved(session, trace, request.getArtifact(), null, result.getExceptions());
                  }
               }

               if (failures) {
                  throw new ArtifactResolutionException(results);
               } else {
                  return results;
               }
            }

            current.close();
            current = exclusive;
         }
      } finally {
         current.close();
      }
   }

   private boolean isLocallyInstalled(LocalArtifactResult lar, VersionResult vr) {
      if (lar.isAvailable()) {
         return true;
      }

      if (lar.getFile() != null) {
         if (vr.getRepository() instanceof LocalRepository) {
            return true;
         }

         if (vr.getRepository() == null && lar.getRequest().getRepositories().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private File getFile(RepositorySystemSession session, Artifact artifact, File file) throws ArtifactTransferException {
      if (artifact.isSnapshot()
         && !artifact.getVersion().equals(artifact.getBaseVersion())
         && ConfigUtils.getBoolean(session, true, "aether.artifactResolver.snapshotNormalization")) {
         String name = file.getName().replace(artifact.getVersion(), artifact.getBaseVersion());
         File dst = new File(file.getParent(), name);
         boolean copy = dst.length() != file.length() || dst.lastModified() != file.lastModified();
         if (copy) {
            try {
               this.fileProcessor.copy(file, dst);
               dst.setLastModified(file.lastModified());
            } catch (IOException e) {
               throw new ArtifactTransferException(artifact, null, e);
            }
         }

         file = dst;
      }

      return file;
   }

   private void performDownloads(RepositorySystemSession session, DefaultArtifactResolver.ResolutionGroup group) {
      List<ArtifactDownload> downloads = this.gatherDownloads(session, group);
      if (!downloads.isEmpty()) {
         for (ArtifactDownload download : downloads) {
            this.artifactDownloading(session, download.getTrace(), download.getArtifact(), group.repository);
         }

         try {
            RepositoryConnector connector = this.repositoryConnectorProvider.newRepositoryConnector(session, group.repository);

            try {
               connector.get(downloads, null);
            } catch (Throwable var8) {
               if (connector != null) {
                  try {
                     connector.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (connector != null) {
               connector.close();
            }
         } catch (NoRepositoryConnectorException var9) {
            NoRepositoryConnectorException e = var9;

            for (ArtifactDownload download : downloads) {
               download.setException(new ArtifactTransferException(download.getArtifact(), group.repository, e));
            }
         }

         this.evaluateDownloads(session, group);
      }
   }

   private List<ArtifactDownload> gatherDownloads(RepositorySystemSession session, DefaultArtifactResolver.ResolutionGroup group) {
      LocalRepositoryManager lrm = session.getLocalRepositoryManager();
      List<ArtifactDownload> downloads = new ArrayList<>();

      for (DefaultArtifactResolver.ResolutionItem item : group.items) {
         Artifact artifact = item.artifact;
         if (!item.resolved.get()) {
            ArtifactDownload download = new ArtifactDownload();
            download.setArtifact(artifact);
            download.setRequestContext(item.request.getRequestContext());
            download.setListener(SafeTransferListener.wrap(session));
            download.setTrace(item.trace);
            if (item.local.getFile() != null) {
               download.setFile(item.local.getFile());
               download.setExistenceCheck(true);
            } else {
               String path = lrm.getPathForRemoteArtifact(artifact, group.repository, item.request.getRequestContext());
               download.setFile(new File(lrm.getRepository().getBasedir(), path));
            }

            boolean snapshot = artifact.isSnapshot();
            RepositoryPolicy policy = this.remoteRepositoryManager.getPolicy(session, group.repository, !snapshot, snapshot);
            int errorPolicy = Utils.getPolicy(session, artifact, group.repository);
            if ((errorPolicy & 3) != 0) {
               UpdateCheck<Artifact, ArtifactTransferException> check = new UpdateCheck<>();
               check.setItem(artifact);
               check.setFile(download.getFile());
               check.setFileValid(false);
               check.setRepository(group.repository);
               check.setPolicy(policy.getUpdatePolicy());
               item.updateCheck = check;
               this.updateCheckManager.checkArtifact(session, check);
               if (!check.isRequired()) {
                  item.result.addException(check.getException());
                  continue;
               }
            }

            download.setChecksumPolicy(policy.getChecksumPolicy());
            download.setRepositories(item.repository.getMirroredRepositories());
            downloads.add(download);
            item.download = download;
         }
      }

      return downloads;
   }

   private void evaluateDownloads(RepositorySystemSession session, DefaultArtifactResolver.ResolutionGroup group) {
      LocalRepositoryManager lrm = session.getLocalRepositoryManager();

      for (DefaultArtifactResolver.ResolutionItem item : group.items) {
         ArtifactDownload download = item.download;
         if (download != null) {
            Artifact artifact = download.getArtifact();
            if (download.getException() == null) {
               item.resolved.set(true);
               item.result.setRepository(group.repository);

               try {
                  artifact = artifact.setFile(this.getFile(session, artifact, download.getFile()));
                  item.result.setArtifact(artifact);
                  lrm.add(session, new LocalArtifactRegistration(artifact, group.repository, download.getSupportedContexts()));
               } catch (ArtifactTransferException e) {
                  download.setException(e);
                  item.result.addException(e);
               }
            } else {
               item.result.addException(download.getException());
            }

            if (item.updateCheck != null) {
               item.updateCheck.setException(download.getException());
               this.updateCheckManager.touchArtifact(session, item.updateCheck);
            }

            this.artifactDownloaded(session, download.getTrace(), artifact, group.repository, download.getException());
            if (download.getException() == null) {
               this.artifactResolved(session, download.getTrace(), artifact, group.repository, null);
            }
         }
      }
   }

   private void artifactResolving(RepositorySystemSession session, RequestTrace trace, Artifact artifact) {
      Builder event = new Builder(session, EventType.ARTIFACT_RESOLVING);
      event.setTrace(trace);
      event.setArtifact(artifact);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void artifactResolved(
      RepositorySystemSession session, RequestTrace trace, Artifact artifact, ArtifactRepository repository, List<Exception> exceptions
   ) {
      Builder event = new Builder(session, EventType.ARTIFACT_RESOLVED);
      event.setTrace(trace);
      event.setArtifact(artifact);
      event.setRepository(repository);
      event.setExceptions(exceptions);
      if (artifact != null) {
         event.setFile(artifact.getFile());
      }

      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void artifactDownloading(RepositorySystemSession session, RequestTrace trace, Artifact artifact, RemoteRepository repository) {
      Builder event = new Builder(session, EventType.ARTIFACT_DOWNLOADING);
      event.setTrace(trace);
      event.setArtifact(artifact);
      event.setRepository(repository);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void artifactDownloaded(RepositorySystemSession session, RequestTrace trace, Artifact artifact, RemoteRepository repository, Exception exception) {
      Builder event = new Builder(session, EventType.ARTIFACT_DOWNLOADED);
      event.setTrace(trace);
      event.setArtifact(artifact);
      event.setRepository(repository);
      event.setException(exception);
      if (artifact != null) {
         event.setFile(artifact.getFile());
      }

      this.repositoryEventDispatcher.dispatch(event.build());
   }

   static class ResolutionGroup {
      final RemoteRepository repository;
      final List<DefaultArtifactResolver.ResolutionItem> items = new ArrayList<>();

      ResolutionGroup(RemoteRepository repository) {
         this.repository = repository;
      }

      boolean matches(RemoteRepository repo) {
         return this.repository.getUrl().equals(repo.getUrl())
            && this.repository.getContentType().equals(repo.getContentType())
            && this.repository.isRepositoryManager() == repo.isRepositoryManager();
      }
   }

   static class ResolutionItem {
      final RequestTrace trace;
      final ArtifactRequest request;
      final ArtifactResult result;
      final LocalArtifactResult local;
      final RemoteRepository repository;
      final Artifact artifact;
      final AtomicBoolean resolved;
      ArtifactDownload download;
      UpdateCheck<Artifact, ArtifactTransferException> updateCheck;

      ResolutionItem(
         RequestTrace trace, Artifact artifact, AtomicBoolean resolved, ArtifactResult result, LocalArtifactResult local, RemoteRepository repository
      ) {
         this.trace = trace;
         this.artifact = artifact;
         this.resolved = resolved;
         this.result = result;
         this.request = result.getRequest();
         this.local = local;
         this.repository = repository;
      }
   }
}
