package org.eclipse.aether.internal.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositoryEvent.Builder;
import org.eclipse.aether.RepositoryEvent.EventType;
import org.eclipse.aether.impl.MetadataResolver;
import org.eclipse.aether.impl.OfflineController;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.RepositoryConnectorProvider;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.impl.UpdateCheckManager;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.repository.LocalMetadataRegistration;
import org.eclipse.aether.repository.LocalMetadataRequest;
import org.eclipse.aether.repository.LocalMetadataResult;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.resolution.MetadataRequest;
import org.eclipse.aether.resolution.MetadataResult;
import org.eclipse.aether.spi.connector.MetadataDownload;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter.Result;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.transfer.MetadataNotFoundException;
import org.eclipse.aether.transfer.MetadataTransferException;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.util.concurrency.ExecutorUtils;
import org.eclipse.aether.util.concurrency.RunnableErrorForwarder;

@Singleton
@Named
public class DefaultMetadataResolver implements MetadataResolver, Service {
   private static final String CONFIG_PROP_THREADS = "aether.metadataResolver.threads";
   private RepositoryEventDispatcher repositoryEventDispatcher;
   private UpdateCheckManager updateCheckManager;
   private RepositoryConnectorProvider repositoryConnectorProvider;
   private RemoteRepositoryManager remoteRepositoryManager;
   private SyncContextFactory syncContextFactory;
   private OfflineController offlineController;
   private RemoteRepositoryFilterManager remoteRepositoryFilterManager;

   @Deprecated
   public DefaultMetadataResolver() {
   }

   @Inject
   public DefaultMetadataResolver(
      RepositoryEventDispatcher repositoryEventDispatcher,
      UpdateCheckManager updateCheckManager,
      RepositoryConnectorProvider repositoryConnectorProvider,
      RemoteRepositoryManager remoteRepositoryManager,
      SyncContextFactory syncContextFactory,
      OfflineController offlineController,
      RemoteRepositoryFilterManager remoteRepositoryFilterManager
   ) {
      this.setRepositoryEventDispatcher(repositoryEventDispatcher);
      this.setUpdateCheckManager(updateCheckManager);
      this.setRepositoryConnectorProvider(repositoryConnectorProvider);
      this.setRemoteRepositoryManager(remoteRepositoryManager);
      this.setSyncContextFactory(syncContextFactory);
      this.setOfflineController(offlineController);
      this.setRemoteRepositoryFilterManager(remoteRepositoryFilterManager);
   }

   @Override
   public void initService(ServiceLocator locator) {
      this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
      this.setUpdateCheckManager(locator.getService(UpdateCheckManager.class));
      this.setRepositoryConnectorProvider(locator.getService(RepositoryConnectorProvider.class));
      this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
      this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
      this.setOfflineController(locator.getService(OfflineController.class));
      this.setRemoteRepositoryFilterManager(locator.getService(RemoteRepositoryFilterManager.class));
   }

   public DefaultMetadataResolver setRepositoryEventDispatcher(RepositoryEventDispatcher repositoryEventDispatcher) {
      this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
      return this;
   }

   public DefaultMetadataResolver setUpdateCheckManager(UpdateCheckManager updateCheckManager) {
      this.updateCheckManager = Objects.requireNonNull(updateCheckManager, "update check manager cannot be null");
      return this;
   }

   public DefaultMetadataResolver setRepositoryConnectorProvider(RepositoryConnectorProvider repositoryConnectorProvider) {
      this.repositoryConnectorProvider = Objects.requireNonNull(repositoryConnectorProvider, "repository connector provider cannot be null");
      return this;
   }

   public DefaultMetadataResolver setRemoteRepositoryManager(RemoteRepositoryManager remoteRepositoryManager) {
      this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
      return this;
   }

   public DefaultMetadataResolver setSyncContextFactory(SyncContextFactory syncContextFactory) {
      this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
      return this;
   }

   public DefaultMetadataResolver setOfflineController(OfflineController offlineController) {
      this.offlineController = Objects.requireNonNull(offlineController, "offline controller cannot be null");
      return this;
   }

   public DefaultMetadataResolver setRemoteRepositoryFilterManager(RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
      this.remoteRepositoryFilterManager = Objects.requireNonNull(remoteRepositoryFilterManager, "remote repository filter manager cannot be null");
      return this;
   }

   @Override
   public List<MetadataResult> resolveMetadata(RepositorySystemSession session, Collection<? extends MetadataRequest> requests) {
      Objects.requireNonNull(session, "session cannot be null");
      Objects.requireNonNull(requests, "requests cannot be null");
      SyncContext shared = this.syncContextFactory.newInstance(session, true);

      List var12;
      try {
         SyncContext exclusive = this.syncContextFactory.newInstance(session, false);

         try {
            Collection<Metadata> metadata = new ArrayList<>(requests.size());

            for (MetadataRequest request : requests) {
               metadata.add(request.getMetadata());
            }

            var12 = this.resolve(shared, exclusive, metadata, session, requests);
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

   private List<MetadataResult> resolve(
      SyncContext shared, SyncContext exclusive, Collection<Metadata> subjects, RepositorySystemSession session, Collection<? extends MetadataRequest> requests
   ) {
      SyncContext current = shared;

      try {
         while (true) {
            current.acquire(null, subjects);
            List<MetadataResult> results = new ArrayList<>(requests.size());
            List<DefaultMetadataResolver.ResolveTask> tasks = new ArrayList<>(requests.size());
            Map<File, Long> localLastUpdates = new HashMap<>();
            RemoteRepositoryFilter remoteRepositoryFilter = this.remoteRepositoryFilterManager.getRemoteRepositoryFilter(session);

            for (MetadataRequest request : requests) {
               RequestTrace trace = RequestTrace.newChild(request.getTrace(), request);
               MetadataResult result = new MetadataResult(request);
               results.add(result);
               Metadata metadata = request.getMetadata();
               RemoteRepository repository = request.getRepository();
               if (repository == null) {
                  LocalRepository localRepo = session.getLocalRepositoryManager().getRepository();
                  this.metadataResolving(session, trace, metadata, localRepo);
                  File localFile = this.getLocalFile(session, metadata);
                  if (localFile != null) {
                     metadata = metadata.setFile(localFile);
                     result.setMetadata(metadata);
                  } else {
                     result.setException(new MetadataNotFoundException(metadata, localRepo));
                  }

                  this.metadataResolved(session, trace, metadata, localRepo, result.getException());
               } else {
                  if (remoteRepositoryFilter != null) {
                     Result filterResult = remoteRepositoryFilter.acceptMetadata(repository, metadata);
                     if (!filterResult.isAccepted()) {
                        result.setException(new MetadataNotFoundException(metadata, repository, filterResult.reasoning()));
                        continue;
                     }
                  }

                  List<RemoteRepository> repositories = this.getEnabledSourceRepositories(repository, metadata.getNature());
                  if (!repositories.isEmpty()) {
                     this.metadataResolving(session, trace, metadata, repository);
                     LocalRepositoryManager lrm = session.getLocalRepositoryManager();
                     LocalMetadataRequest localRequest = new LocalMetadataRequest(metadata, repository, request.getRequestContext());
                     LocalMetadataResult lrmResult = lrm.find(session, localRequest);
                     File metadataFile = lrmResult.getFile();

                     try {
                        Utils.checkOffline(session, this.offlineController, repository);
                     } catch (RepositoryOfflineException e) {
                        if (metadataFile != null) {
                           metadata = metadata.setFile(metadataFile);
                           result.setMetadata(metadata);
                        } else {
                           String msg = "Cannot access "
                              + repository.getId()
                              + " ("
                              + repository.getUrl()
                              + ") in offline mode and the metadata "
                              + metadata
                              + " has not been downloaded from it before";
                           result.setException(new MetadataNotFoundException(metadata, repository, msg, e));
                        }

                        this.metadataResolved(session, trace, metadata, repository, result.getException());
                        continue;
                     }

                     Long localLastUpdate = null;
                     if (request.isFavorLocalRepository()) {
                        File localFile = this.getLocalFile(session, metadata);
                        localLastUpdate = localLastUpdates.get(localFile);
                        if (localLastUpdate == null) {
                           localLastUpdate = localFile != null ? localFile.lastModified() : 0L;
                           localLastUpdates.put(localFile, localLastUpdate);
                        }
                     }

                     List<UpdateCheck<Metadata, MetadataTransferException>> checks = new ArrayList<>();
                     Exception exception = null;

                     for (RemoteRepository repo : repositories) {
                        UpdateCheck<Metadata, MetadataTransferException> check = new UpdateCheck<>();
                        check.setLocalLastUpdated(localLastUpdate != null ? localLastUpdate : 0L);
                        check.setItem(metadata);
                        File checkFile = new File(
                           session.getLocalRepository().getBasedir(),
                           session.getLocalRepositoryManager().getPathForRemoteMetadata(metadata, repository, request.getRequestContext())
                        );
                        check.setFile(checkFile);
                        check.setRepository(repository);
                        check.setAuthoritativeRepository(repo);
                        check.setPolicy(this.getPolicy(session, repo, metadata.getNature()).getUpdatePolicy());
                        if (lrmResult.isStale()) {
                           checks.add(check);
                        } else {
                           this.updateCheckManager.checkMetadata(session, check);
                           if (check.isRequired()) {
                              checks.add(check);
                           } else if (exception == null) {
                              exception = check.getException();
                           }
                        }
                     }

                     if (!checks.isEmpty()) {
                        RepositoryPolicy policy = this.getPolicy(session, repository, metadata.getNature());
                        File installFile = new File(
                           session.getLocalRepository().getBasedir(),
                           session.getLocalRepositoryManager().getPathForRemoteMetadata(metadata, request.getRepository(), request.getRequestContext())
                        );
                        DefaultMetadataResolver.ResolveTask task = new DefaultMetadataResolver.ResolveTask(
                           session, trace, result, installFile, checks, policy.getChecksumPolicy()
                        );
                        tasks.add(task);
                     } else {
                        result.setException(exception);
                        if (metadataFile != null) {
                           metadata = metadata.setFile(metadataFile);
                           result.setMetadata(metadata);
                        }

                        this.metadataResolved(session, trace, metadata, repository, result.getException());
                     }
                  }
               }
            }

            if (tasks.isEmpty() || current != shared) {
               if (!tasks.isEmpty()) {
                  int threads = ExecutorUtils.threadCount(session, 4, "aether.metadataResolver.threads");
                  Executor executor = ExecutorUtils.executor(Math.min(tasks.size(), threads), this.getClass().getSimpleName() + '-');

                  try {
                     RunnableErrorForwarder errorForwarder = new RunnableErrorForwarder();

                     for (DefaultMetadataResolver.ResolveTask task : tasks) {
                        this.metadataDownloading(task.session, task.trace, task.request.getMetadata(), task.request.getRepository());
                        executor.execute(errorForwarder.wrap(task));
                     }

                     errorForwarder.await();

                     for (DefaultMetadataResolver.ResolveTask task : tasks) {
                        for (UpdateCheck<Metadata, MetadataTransferException> check : task.checks) {
                           this.updateCheckManager.touchMetadata(task.session, check.setException(task.exception));
                        }

                        this.metadataDownloaded(
                           session, task.trace, task.request.getMetadata(), task.request.getRepository(), task.metadataFile, task.exception
                        );
                        task.result.setException(task.exception);
                     }
                  } finally {
                     ExecutorUtils.shutdown(executor);
                  }

                  for (DefaultMetadataResolver.ResolveTask task : tasks) {
                     Metadata metadata = task.request.getMetadata();
                     LocalMetadataRequest localRequest = new LocalMetadataRequest(metadata, task.request.getRepository(), task.request.getRequestContext());
                     File metadataFile = session.getLocalRepositoryManager().find(session, localRequest).getFile();
                     if (metadataFile != null) {
                        metadata = metadata.setFile(metadataFile);
                        task.result.setMetadata(metadata);
                     }

                     if (task.result.getException() == null) {
                        task.result.setUpdated(true);
                     }

                     this.metadataResolved(session, task.trace, metadata, task.request.getRepository(), task.result.getException());
                  }
               }

               return results;
            }

            current.close();
            current = exclusive;
         }
      } finally {
         current.close();
      }
   }

   private File getLocalFile(RepositorySystemSession session, Metadata metadata) {
      LocalRepositoryManager lrm = session.getLocalRepositoryManager();
      LocalMetadataResult localResult = lrm.find(session, new LocalMetadataRequest(metadata, null, null));
      return localResult.getFile();
   }

   private List<RemoteRepository> getEnabledSourceRepositories(RemoteRepository repository, Metadata.Nature nature) {
      List<RemoteRepository> repositories = new ArrayList<>();
      if (repository.isRepositoryManager()) {
         for (RemoteRepository repo : repository.getMirroredRepositories()) {
            if (this.isEnabled(repo, nature)) {
               repositories.add(repo);
            }
         }
      } else if (this.isEnabled(repository, nature)) {
         repositories.add(repository);
      }

      return repositories;
   }

   private boolean isEnabled(RemoteRepository repository, Metadata.Nature nature) {
      return !Metadata.Nature.SNAPSHOT.equals(nature) && repository.getPolicy(false).isEnabled()
         ? true
         : !Metadata.Nature.RELEASE.equals(nature) && repository.getPolicy(true).isEnabled();
   }

   private RepositoryPolicy getPolicy(RepositorySystemSession session, RemoteRepository repository, Metadata.Nature nature) {
      boolean releases = !Metadata.Nature.SNAPSHOT.equals(nature);
      boolean snapshots = !Metadata.Nature.RELEASE.equals(nature);
      return this.remoteRepositoryManager.getPolicy(session, repository, releases, snapshots);
   }

   private void metadataResolving(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository) {
      Builder event = new Builder(session, EventType.METADATA_RESOLVING);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setRepository(repository);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void metadataResolved(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, Exception exception) {
      Builder event = new Builder(session, EventType.METADATA_RESOLVED);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setRepository(repository);
      event.setException(exception);
      event.setFile(metadata.getFile());
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void metadataDownloading(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository) {
      Builder event = new Builder(session, EventType.METADATA_DOWNLOADING);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setRepository(repository);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void metadataDownloaded(
      RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, File file, Exception exception
   ) {
      Builder event = new Builder(session, EventType.METADATA_DOWNLOADED);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setRepository(repository);
      event.setException(exception);
      event.setFile(file);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   class ResolveTask implements Runnable {
      final RepositorySystemSession session;
      final RequestTrace trace;
      final MetadataResult result;
      final MetadataRequest request;
      final File metadataFile;
      final String policy;
      final List<UpdateCheck<Metadata, MetadataTransferException>> checks;
      volatile MetadataTransferException exception;

      ResolveTask(
         RepositorySystemSession session,
         RequestTrace trace,
         MetadataResult result,
         File metadataFile,
         List<UpdateCheck<Metadata, MetadataTransferException>> checks,
         String policy
      ) {
         this.session = session;
         this.trace = trace;
         this.result = result;
         this.request = result.getRequest();
         this.metadataFile = metadataFile;
         this.policy = policy;
         this.checks = checks;
      }

      @Override
      public void run() {
         Metadata metadata = this.request.getMetadata();
         RemoteRepository requestRepository = this.request.getRepository();

         try {
            List<RemoteRepository> repositories = new ArrayList<>();

            for (UpdateCheck<Metadata, MetadataTransferException> check : this.checks) {
               repositories.add(check.getAuthoritativeRepository());
            }

            MetadataDownload download = new MetadataDownload();
            download.setMetadata(metadata);
            download.setRequestContext(this.request.getRequestContext());
            download.setFile(this.metadataFile);
            download.setChecksumPolicy(this.policy);
            download.setRepositories(repositories);
            download.setListener(SafeTransferListener.wrap(this.session));
            download.setTrace(this.trace);
            RepositoryConnector connector = DefaultMetadataResolver.this.repositoryConnectorProvider.newRepositoryConnector(this.session, requestRepository);

            try {
               connector.get(null, Collections.singletonList(download));
            } catch (Throwable var9) {
               if (connector != null) {
                  try {
                     connector.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (connector != null) {
               connector.close();
            }

            this.exception = download.getException();
            if (this.exception == null) {
               List<String> contexts = Collections.singletonList(this.request.getRequestContext());
               LocalMetadataRegistration registration = new LocalMetadataRegistration(metadata, requestRepository, contexts);
               this.session.getLocalRepositoryManager().add(this.session, registration);
            } else if (this.request.isDeleteLocalCopyIfMissing() && this.exception instanceof MetadataNotFoundException) {
               download.getFile().delete();
            }
         } catch (NoRepositoryConnectorException e) {
            this.exception = new MetadataTransferException(metadata, requestRepository, e);
         }
      }
   }
}
