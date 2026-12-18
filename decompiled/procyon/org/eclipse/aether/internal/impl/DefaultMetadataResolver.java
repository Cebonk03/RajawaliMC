// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.RepositoryEvent;
import java.util.concurrent.Executor;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.repository.LocalMetadataResult;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import java.util.Map;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.util.concurrency.RunnableErrorForwarder;
import org.eclipse.aether.util.concurrency.ExecutorUtils;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.transfer.MetadataTransferException;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.repository.LocalMetadataRequest;
import org.eclipse.aether.transfer.MetadataNotFoundException;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.RequestTrace;
import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.metadata.Metadata;
import java.util.ArrayList;
import org.eclipse.aether.resolution.MetadataResult;
import java.util.List;
import org.eclipse.aether.resolution.MetadataRequest;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.impl.OfflineController;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.RepositoryConnectorProvider;
import org.eclipse.aether.impl.UpdateCheckManager;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.MetadataResolver;

@Singleton
@Named
public class DefaultMetadataResolver implements MetadataResolver, Service
{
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
    public DefaultMetadataResolver(final RepositoryEventDispatcher repositoryEventDispatcher, final UpdateCheckManager updateCheckManager, final RepositoryConnectorProvider repositoryConnectorProvider, final RemoteRepositoryManager remoteRepositoryManager, final SyncContextFactory syncContextFactory, final OfflineController offlineController, final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
        this.setRepositoryEventDispatcher(repositoryEventDispatcher);
        this.setUpdateCheckManager(updateCheckManager);
        this.setRepositoryConnectorProvider(repositoryConnectorProvider);
        this.setRemoteRepositoryManager(remoteRepositoryManager);
        this.setSyncContextFactory(syncContextFactory);
        this.setOfflineController(offlineController);
        this.setRemoteRepositoryFilterManager(remoteRepositoryFilterManager);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
        this.setUpdateCheckManager(locator.getService(UpdateCheckManager.class));
        this.setRepositoryConnectorProvider(locator.getService(RepositoryConnectorProvider.class));
        this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
        this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
        this.setOfflineController(locator.getService(OfflineController.class));
        this.setRemoteRepositoryFilterManager(locator.getService(RemoteRepositoryFilterManager.class));
    }
    
    public DefaultMetadataResolver setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setUpdateCheckManager(final UpdateCheckManager updateCheckManager) {
        this.updateCheckManager = Objects.requireNonNull(updateCheckManager, "update check manager cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setRepositoryConnectorProvider(final RepositoryConnectorProvider repositoryConnectorProvider) {
        this.repositoryConnectorProvider = Objects.requireNonNull(repositoryConnectorProvider, "repository connector provider cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setOfflineController(final OfflineController offlineController) {
        this.offlineController = Objects.requireNonNull(offlineController, "offline controller cannot be null");
        return this;
    }
    
    public DefaultMetadataResolver setRemoteRepositoryFilterManager(final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
        this.remoteRepositoryFilterManager = Objects.requireNonNull(remoteRepositoryFilterManager, "remote repository filter manager cannot be null");
        return this;
    }
    
    @Override
    public List<MetadataResult> resolveMetadata(final RepositorySystemSession session, final Collection<? extends MetadataRequest> requests) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(requests, "requests cannot be null");
        try (final SyncContext shared = this.syncContextFactory.newInstance(session, true);
             final SyncContext exclusive = this.syncContextFactory.newInstance(session, false)) {
            final Collection<Metadata> metadata = new ArrayList<Metadata>(requests.size());
            for (final MetadataRequest request : requests) {
                metadata.add(request.getMetadata());
            }
            return this.resolve(shared, exclusive, metadata, session, requests);
        }
    }
    
    private List<MetadataResult> resolve(final SyncContext shared, final SyncContext exclusive, final Collection<Metadata> subjects, final RepositorySystemSession session, final Collection<? extends MetadataRequest> requests) {
        SyncContext current = shared;
        try {
            List<MetadataResult> results;
            List<DefaultMetadataResolver.ResolveTask> tasks;
            while (true) {
                current.acquire((Collection)null, (Collection)subjects);
                results = new ArrayList<MetadataResult>(requests.size());
                tasks = new ArrayList<DefaultMetadataResolver.ResolveTask>(requests.size());
                final Map<File, Long> localLastUpdates = new HashMap<File, Long>();
                final RemoteRepositoryFilter remoteRepositoryFilter = this.remoteRepositoryFilterManager.getRemoteRepositoryFilter(session);
                for (final MetadataRequest request : requests) {
                    final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
                    final MetadataResult result = new MetadataResult(request);
                    results.add(result);
                    Metadata metadata = request.getMetadata();
                    final RemoteRepository repository = request.getRepository();
                    if (repository == null) {
                        final LocalRepository localRepo = session.getLocalRepositoryManager().getRepository();
                        this.metadataResolving(session, trace, metadata, localRepo);
                        final File localFile = this.getLocalFile(session, metadata);
                        if (localFile != null) {
                            metadata = metadata.setFile(localFile);
                            result.setMetadata(metadata);
                        }
                        else {
                            result.setException((Exception)new MetadataNotFoundException(metadata, localRepo));
                        }
                        this.metadataResolved(session, trace, metadata, localRepo, result.getException());
                    }
                    else {
                        if (remoteRepositoryFilter != null) {
                            final RemoteRepositoryFilter.Result filterResult = remoteRepositoryFilter.acceptMetadata(repository, metadata);
                            if (!filterResult.isAccepted()) {
                                result.setException((Exception)new MetadataNotFoundException(metadata, repository, filterResult.reasoning()));
                                continue;
                            }
                        }
                        final List<RemoteRepository> repositories = this.getEnabledSourceRepositories(repository, metadata.getNature());
                        if (repositories.isEmpty()) {
                            continue;
                        }
                        this.metadataResolving(session, trace, metadata, repository);
                        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
                        final LocalMetadataRequest localRequest = new LocalMetadataRequest(metadata, repository, request.getRequestContext());
                        final LocalMetadataResult lrmResult = lrm.find(session, localRequest);
                        final File metadataFile = lrmResult.getFile();
                        try {
                            Utils.checkOffline(session, this.offlineController, repository);
                        }
                        catch (final RepositoryOfflineException e) {
                            if (metadataFile != null) {
                                metadata = metadata.setFile(metadataFile);
                                result.setMetadata(metadata);
                            }
                            else {
                                final String msg = "Cannot access " + repository.getId() + " (" + repository.getUrl() + ") in offline mode and the metadata " + metadata + " has not been downloaded from it before";
                                result.setException((Exception)new MetadataNotFoundException(metadata, repository, msg, e));
                            }
                            this.metadataResolved(session, trace, metadata, repository, result.getException());
                            continue;
                        }
                        Long localLastUpdate = null;
                        if (request.isFavorLocalRepository()) {
                            final File localFile2 = this.getLocalFile(session, metadata);
                            localLastUpdate = localLastUpdates.get(localFile2);
                            if (localLastUpdate == null) {
                                localLastUpdate = ((localFile2 != null) ? localFile2.lastModified() : 0L);
                                localLastUpdates.put(localFile2, localLastUpdate);
                            }
                        }
                        final List<UpdateCheck<Metadata, MetadataTransferException>> checks = new ArrayList<UpdateCheck<Metadata, MetadataTransferException>>();
                        Exception exception = null;
                        for (final RemoteRepository repo : repositories) {
                            final UpdateCheck<Metadata, MetadataTransferException> check = (UpdateCheck<Metadata, MetadataTransferException>)new UpdateCheck();
                            check.setLocalLastUpdated((localLastUpdate != null) ? ((long)localLastUpdate) : 0L);
                            check.setItem((Object)metadata);
                            final File checkFile = new File(session.getLocalRepository().getBasedir(), session.getLocalRepositoryManager().getPathForRemoteMetadata(metadata, repository, request.getRequestContext()));
                            check.setFile(checkFile);
                            check.setRepository(repository);
                            check.setAuthoritativeRepository(repo);
                            check.setPolicy(this.getPolicy(session, repo, metadata.getNature()).getUpdatePolicy());
                            if (lrmResult.isStale()) {
                                checks.add(check);
                            }
                            else {
                                this.updateCheckManager.checkMetadata(session, check);
                                if (check.isRequired()) {
                                    checks.add(check);
                                }
                                else {
                                    if (exception != null) {
                                        continue;
                                    }
                                    exception = check.getException();
                                }
                            }
                        }
                        if (!checks.isEmpty()) {
                            final RepositoryPolicy policy = this.getPolicy(session, repository, metadata.getNature());
                            final File installFile = new File(session.getLocalRepository().getBasedir(), session.getLocalRepositoryManager().getPathForRemoteMetadata(metadata, request.getRepository(), request.getRequestContext()));
                            final DefaultMetadataResolver.ResolveTask task = new DefaultMetadataResolver.ResolveTask(this, session, trace, result, installFile, (List)checks, policy.getChecksumPolicy());
                            tasks.add(task);
                        }
                        else {
                            result.setException(exception);
                            if (metadataFile != null) {
                                metadata = metadata.setFile(metadataFile);
                                result.setMetadata(metadata);
                            }
                            this.metadataResolved(session, trace, metadata, repository, result.getException());
                        }
                    }
                }
                if (tasks.isEmpty() || current != shared) {
                    break;
                }
                current.close();
                current = exclusive;
            }
            if (!tasks.isEmpty()) {
                final int threads = ExecutorUtils.threadCount(session, 4, new String[] { "aether.metadataResolver.threads" });
                final Executor executor = ExecutorUtils.executor(Math.min(tasks.size(), threads), this.getClass().getSimpleName() + '-');
                try {
                    final RunnableErrorForwarder errorForwarder = new RunnableErrorForwarder();
                    for (final DefaultMetadataResolver.ResolveTask task2 : tasks) {
                        this.metadataDownloading(task2.session, task2.trace, task2.request.getMetadata(), task2.request.getRepository());
                        executor.execute(errorForwarder.wrap((Runnable)task2));
                    }
                    errorForwarder.await();
                    for (final DefaultMetadataResolver.ResolveTask task2 : tasks) {
                        for (final UpdateCheck<Metadata, MetadataTransferException> check2 : task2.checks) {
                            this.updateCheckManager.touchMetadata(task2.session, (UpdateCheck<Metadata, MetadataTransferException>)check2.setException((RepositoryException)task2.exception));
                        }
                        this.metadataDownloaded(session, task2.trace, task2.request.getMetadata(), task2.request.getRepository(), task2.metadataFile, task2.exception);
                        task2.result.setException((Exception)task2.exception);
                    }
                }
                finally {
                    ExecutorUtils.shutdown(executor);
                }
                for (final DefaultMetadataResolver.ResolveTask task3 : tasks) {
                    Metadata metadata = task3.request.getMetadata();
                    final LocalMetadataRequest localRequest2 = new LocalMetadataRequest(metadata, task3.request.getRepository(), task3.request.getRequestContext());
                    final File metadataFile2 = session.getLocalRepositoryManager().find(session, localRequest2).getFile();
                    if (metadataFile2 != null) {
                        metadata = metadata.setFile(metadataFile2);
                        task3.result.setMetadata(metadata);
                    }
                    if (task3.result.getException() == null) {
                        task3.result.setUpdated(true);
                    }
                    this.metadataResolved(session, task3.trace, metadata, task3.request.getRepository(), task3.result.getException());
                }
            }
            return results;
        }
        finally {
            current.close();
        }
    }
    
    private File getLocalFile(final RepositorySystemSession session, final Metadata metadata) {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        final LocalMetadataResult localResult = lrm.find(session, new LocalMetadataRequest(metadata, (RemoteRepository)null, (String)null));
        return localResult.getFile();
    }
    
    private List<RemoteRepository> getEnabledSourceRepositories(final RemoteRepository repository, final Metadata.Nature nature) {
        final List<RemoteRepository> repositories = new ArrayList<RemoteRepository>();
        if (repository.isRepositoryManager()) {
            for (final RemoteRepository repo : repository.getMirroredRepositories()) {
                if (this.isEnabled(repo, nature)) {
                    repositories.add(repo);
                }
            }
        }
        else if (this.isEnabled(repository, nature)) {
            repositories.add(repository);
        }
        return repositories;
    }
    
    private boolean isEnabled(final RemoteRepository repository, final Metadata.Nature nature) {
        return (!Metadata.Nature.SNAPSHOT.equals((Object)nature) && repository.getPolicy(false).isEnabled()) || (!Metadata.Nature.RELEASE.equals((Object)nature) && repository.getPolicy(true).isEnabled());
    }
    
    private RepositoryPolicy getPolicy(final RepositorySystemSession session, final RemoteRepository repository, final Metadata.Nature nature) {
        final boolean releases = !Metadata.Nature.SNAPSHOT.equals((Object)nature);
        final boolean snapshots = !Metadata.Nature.RELEASE.equals((Object)nature);
        return this.remoteRepositoryManager.getPolicy(session, repository, releases, snapshots);
    }
    
    private void metadataResolving(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_RESOLVING);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository(repository);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void metadataResolved(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_RESOLVED);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository(repository);
        event.setException(exception);
        event.setFile(metadata.getFile());
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void metadataDownloading(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_DOWNLOADING);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository(repository);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void metadataDownloaded(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final File file, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_DOWNLOADED);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository(repository);
        event.setException(exception);
        event.setFile(file);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
}
