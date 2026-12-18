// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.spi.connector.MetadataDownload;
import org.eclipse.aether.spi.connector.ArtifactDownload;
import java.io.IOException;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalArtifactResult;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.aether.repository.LocalArtifactRegistration;
import org.eclipse.aether.transfer.ArtifactTransferException;
import org.eclipse.aether.repository.LocalArtifactRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.transfer.ArtifactFilteredOutException;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import java.io.File;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.util.ConfigUtils;
import java.util.Iterator;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.artifact.Artifact;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import java.util.Collection;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.log.LoggerFactory;
import java.util.Collections;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.spi.resolution.ArtifactResolverPostProcessor;
import java.util.Map;
import org.eclipse.aether.impl.OfflineController;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.RepositoryConnectorProvider;
import org.eclipse.aether.impl.UpdateCheckManager;
import org.eclipse.aether.impl.VersionResolver;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.spi.io.FileProcessor;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.ArtifactResolver;

@Singleton
@Named
public class DefaultArtifactResolver implements ArtifactResolver, Service
{
    private static final String CONFIG_PROP_SNAPSHOT_NORMALIZATION = "aether.artifactResolver.snapshotNormalization";
    private static final String CONFIG_PROP_SIMPLE_LRM_INTEROP = "aether.artifactResolver.simpleLrmInterop";
    private static final Logger LOGGER;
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
    public DefaultArtifactResolver(final FileProcessor fileProcessor, final RepositoryEventDispatcher repositoryEventDispatcher, final VersionResolver versionResolver, final UpdateCheckManager updateCheckManager, final RepositoryConnectorProvider repositoryConnectorProvider, final RemoteRepositoryManager remoteRepositoryManager, final SyncContextFactory syncContextFactory, final OfflineController offlineController, final Map<String, ArtifactResolverPostProcessor> artifactResolverPostProcessors, final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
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
    public void initService(final ServiceLocator locator) {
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
    public DefaultArtifactResolver setLoggerFactory(final LoggerFactory loggerFactory) {
        return this;
    }
    
    public DefaultArtifactResolver setFileProcessor(final FileProcessor fileProcessor) {
        this.fileProcessor = Objects.requireNonNull(fileProcessor, "file processor cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setVersionResolver(final VersionResolver versionResolver) {
        this.versionResolver = Objects.requireNonNull(versionResolver, "version resolver cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setUpdateCheckManager(final UpdateCheckManager updateCheckManager) {
        this.updateCheckManager = Objects.requireNonNull(updateCheckManager, "update check manager cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setRepositoryConnectorProvider(final RepositoryConnectorProvider repositoryConnectorProvider) {
        this.repositoryConnectorProvider = Objects.requireNonNull(repositoryConnectorProvider, "repository connector provider cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setOfflineController(final OfflineController offlineController) {
        this.offlineController = Objects.requireNonNull(offlineController, "offline controller cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setArtifactResolverPostProcessors(final Map<String, ArtifactResolverPostProcessor> artifactResolverPostProcessors) {
        this.artifactResolverPostProcessors = Objects.requireNonNull(artifactResolverPostProcessors, "artifact resolver post-processors cannot be null");
        return this;
    }
    
    public DefaultArtifactResolver setRemoteRepositoryFilterManager(final RemoteRepositoryFilterManager remoteRepositoryFilterManager) {
        this.remoteRepositoryFilterManager = Objects.requireNonNull(remoteRepositoryFilterManager, "remote repository filter manager cannot be null");
        return this;
    }
    
    @Override
    public ArtifactResult resolveArtifact(final RepositorySystemSession session, final ArtifactRequest request) throws ArtifactResolutionException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        return this.resolveArtifacts(session, Collections.singleton(request)).get(0);
    }
    
    @Override
    public List<ArtifactResult> resolveArtifacts(final RepositorySystemSession session, final Collection<? extends ArtifactRequest> requests) throws ArtifactResolutionException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(requests, "requests cannot be null");
        try (final SyncContext shared = this.syncContextFactory.newInstance(session, true);
             final SyncContext exclusive = this.syncContextFactory.newInstance(session, false)) {
            final Collection<Artifact> artifacts = new ArrayList<Artifact>(requests.size());
            for (final ArtifactRequest request : requests) {
                if (request.getArtifact().getProperty("localPath", null) != null) {
                    continue;
                }
                artifacts.add(request.getArtifact());
            }
            return this.resolve(shared, exclusive, artifacts, session, requests);
        }
    }
    
    private List<ArtifactResult> resolve(final SyncContext shared, final SyncContext exclusive, final Collection<Artifact> subjects, final RepositorySystemSession session, final Collection<? extends ArtifactRequest> requests) throws ArtifactResolutionException {
        SyncContext current = shared;
        try {
            boolean failures;
            List<ArtifactResult> results;
            List<DefaultArtifactResolver.ResolutionGroup> groups;
            while (true) {
                current.acquire((Collection)subjects, (Collection)null);
                failures = false;
                results = new ArrayList<ArtifactResult>(requests.size());
                final boolean simpleLrmInterop = ConfigUtils.getBoolean(session, false, "aether.artifactResolver.simpleLrmInterop");
                final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
                final WorkspaceReader workspace = session.getWorkspaceReader();
                groups = new ArrayList<DefaultArtifactResolver.ResolutionGroup>();
                final RemoteRepositoryFilter filter = this.remoteRepositoryFilterManager.getRemoteRepositoryFilter(session);
                for (final ArtifactRequest request : requests) {
                    final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
                    final ArtifactResult result = new ArtifactResult(request);
                    results.add(result);
                    Artifact artifact = request.getArtifact();
                    if (current == shared) {
                        this.artifactResolving(session, trace, artifact);
                    }
                    final String localPath = artifact.getProperty("localPath", null);
                    if (localPath != null) {
                        final File file = new File(localPath);
                        if (!file.isFile()) {
                            failures = true;
                            result.addException((Exception)new ArtifactNotFoundException(artifact, null));
                        }
                        else {
                            artifact = artifact.setFile(file);
                            result.setArtifact(artifact);
                            this.artifactResolved(session, trace, artifact, null, result.getExceptions());
                        }
                    }
                    else {
                        final List<RemoteRepository> remoteRepositories = request.getRepositories();
                        List<RemoteRepository> filteredRemoteRepositories = new ArrayList<RemoteRepository>(remoteRepositories);
                        if (filter != null) {
                            for (final RemoteRepository repository : remoteRepositories) {
                                final RemoteRepositoryFilter.Result filterResult = filter.acceptArtifact(repository, artifact);
                                if (!filterResult.isAccepted()) {
                                    result.addException((Exception)new ArtifactFilteredOutException(artifact, repository, filterResult.reasoning()));
                                    filteredRemoteRepositories.remove(repository);
                                }
                            }
                        }
                        VersionResult versionResult;
                        try {
                            final VersionRequest versionRequest = new VersionRequest(artifact, (List)filteredRemoteRepositories, request.getRequestContext());
                            versionRequest.setTrace(trace);
                            versionResult = this.versionResolver.resolveVersion(session, versionRequest);
                        }
                        catch (final VersionResolutionException e) {
                            result.addException((Exception)e);
                            continue;
                        }
                        artifact = artifact.setVersion(versionResult.getVersion());
                        if (versionResult.getRepository() != null) {
                            if (versionResult.getRepository() instanceof RemoteRepository) {
                                filteredRemoteRepositories = Collections.singletonList(versionResult.getRepository());
                            }
                            else {
                                filteredRemoteRepositories = Collections.emptyList();
                            }
                        }
                        if (workspace != null) {
                            final File file2 = workspace.findArtifact(artifact);
                            if (file2 != null) {
                                artifact = artifact.setFile(file2);
                                result.setArtifact(artifact);
                                result.setRepository((ArtifactRepository)workspace.getRepository());
                                this.artifactResolved(session, trace, artifact, result.getRepository(), null);
                                continue;
                            }
                        }
                        final LocalArtifactResult local = lrm.find(session, new LocalArtifactRequest(artifact, (List)filteredRemoteRepositories, request.getRequestContext()));
                        result.setLocalArtifactResult(local);
                        final boolean found = (filter != null && local.isAvailable()) || this.isLocallyInstalled(local, versionResult);
                        if (found) {
                            if (local.getRepository() != null) {
                                result.setRepository((ArtifactRepository)local.getRepository());
                            }
                            else {
                                result.setRepository((ArtifactRepository)lrm.getRepository());
                            }
                            try {
                                artifact = artifact.setFile(this.getFile(session, artifact, local.getFile()));
                                result.setArtifact(artifact);
                                this.artifactResolved(session, trace, artifact, result.getRepository(), null);
                            }
                            catch (final ArtifactTransferException e2) {
                                result.addException((Exception)e2);
                            }
                            if (filter != null || !simpleLrmInterop || local.isAvailable()) {
                                continue;
                            }
                            lrm.add(session, new LocalArtifactRegistration(artifact));
                        }
                        else {
                            if (local.getFile() != null) {
                                DefaultArtifactResolver.LOGGER.info("Artifact {} is present in the local repository, but cached from a remote repository ID that is unavailable in current build context, verifying that is downloadable from {}", artifact, remoteRepositories);
                            }
                            DefaultArtifactResolver.LOGGER.debug("Resolving artifact {} from {}", artifact, remoteRepositories);
                            final AtomicBoolean resolved = new AtomicBoolean(false);
                            Iterator<DefaultArtifactResolver.ResolutionGroup> groupIt = groups.iterator();
                            for (final RemoteRepository repo : filteredRemoteRepositories) {
                                if (!repo.getPolicy(artifact.isSnapshot()).isEnabled()) {
                                    continue;
                                }
                                try {
                                    Utils.checkOffline(session, this.offlineController, repo);
                                }
                                catch (final RepositoryOfflineException e3) {
                                    final Exception exception = new ArtifactNotFoundException(artifact, repo, "Cannot access " + repo.getId() + " (" + repo.getUrl() + ") in offline mode and the artifact " + artifact + " has not been downloaded from it before.", e3);
                                    result.addException(exception);
                                    continue;
                                }
                                DefaultArtifactResolver.ResolutionGroup group = null;
                                while (groupIt.hasNext()) {
                                    final DefaultArtifactResolver.ResolutionGroup t = groupIt.next();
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
                    break;
                }
                current.close();
                current = exclusive;
            }
            for (final DefaultArtifactResolver.ResolutionGroup group2 : groups) {
                this.performDownloads(session, group2);
            }
            for (final ArtifactResolverPostProcessor artifactResolverPostProcessor : this.artifactResolverPostProcessors.values()) {
                artifactResolverPostProcessor.postProcess(session, (List)results);
            }
            for (final ArtifactResult result2 : results) {
                final ArtifactRequest request2 = result2.getRequest();
                final Artifact artifact2 = result2.getArtifact();
                if (artifact2 == null || artifact2.getFile() == null) {
                    failures = true;
                    if (result2.getExceptions().isEmpty()) {
                        final Exception exception2 = new ArtifactNotFoundException(request2.getArtifact(), null);
                        result2.addException(exception2);
                    }
                    final RequestTrace trace2 = RequestTrace.newChild(request2.getTrace(), (Object)request2);
                    this.artifactResolved(session, trace2, request2.getArtifact(), null, result2.getExceptions());
                }
            }
            if (failures) {
                throw new ArtifactResolutionException(results);
            }
            return results;
        }
        finally {
            current.close();
        }
    }
    
    private boolean isLocallyInstalled(final LocalArtifactResult lar, final VersionResult vr) {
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
    
    private File getFile(final RepositorySystemSession session, final Artifact artifact, File file) throws ArtifactTransferException {
        if (artifact.isSnapshot() && !artifact.getVersion().equals(artifact.getBaseVersion()) && ConfigUtils.getBoolean(session, true, "aether.artifactResolver.snapshotNormalization")) {
            final String name = file.getName().replace(artifact.getVersion(), artifact.getBaseVersion());
            final File dst = new File(file.getParent(), name);
            final boolean copy = dst.length() != file.length() || dst.lastModified() != file.lastModified();
            if (copy) {
                try {
                    this.fileProcessor.copy(file, dst);
                    dst.setLastModified(file.lastModified());
                }
                catch (final IOException e) {
                    throw new ArtifactTransferException(artifact, null, e);
                }
            }
            file = dst;
        }
        return file;
    }
    
    private void performDownloads(final RepositorySystemSession session, final DefaultArtifactResolver.ResolutionGroup group) {
        final List<ArtifactDownload> downloads = this.gatherDownloads(session, group);
        if (downloads.isEmpty()) {
            return;
        }
        for (final ArtifactDownload download : downloads) {
            this.artifactDownloading(session, download.getTrace(), download.getArtifact(), group.repository);
        }
        try (final RepositoryConnector connector = this.repositoryConnectorProvider.newRepositoryConnector(session, group.repository)) {
            connector.get(downloads, null);
        }
        catch (final NoRepositoryConnectorException e) {
            for (final ArtifactDownload download2 : downloads) {
                download2.setException(new ArtifactTransferException(download2.getArtifact(), group.repository, e));
            }
        }
        this.evaluateDownloads(session, group);
    }
    
    private List<ArtifactDownload> gatherDownloads(final RepositorySystemSession session, final DefaultArtifactResolver.ResolutionGroup group) {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        final List<ArtifactDownload> downloads = new ArrayList<ArtifactDownload>();
        for (final DefaultArtifactResolver.ResolutionItem item : group.items) {
            final Artifact artifact = item.artifact;
            if (item.resolved.get()) {
                continue;
            }
            final ArtifactDownload download = new ArtifactDownload();
            download.setArtifact(artifact);
            download.setRequestContext(item.request.getRequestContext());
            download.setListener(SafeTransferListener.wrap(session));
            download.setTrace(item.trace);
            if (item.local.getFile() != null) {
                download.setFile(item.local.getFile());
                download.setExistenceCheck(true);
            }
            else {
                final String path = lrm.getPathForRemoteArtifact(artifact, group.repository, item.request.getRequestContext());
                download.setFile(new File(lrm.getRepository().getBasedir(), path));
            }
            final boolean snapshot = artifact.isSnapshot();
            final RepositoryPolicy policy = this.remoteRepositoryManager.getPolicy(session, group.repository, !snapshot, snapshot);
            final int errorPolicy = Utils.getPolicy(session, artifact, group.repository);
            if ((errorPolicy & 0x3) != 0x0) {
                final UpdateCheck<Artifact, ArtifactTransferException> check = (UpdateCheck<Artifact, ArtifactTransferException>)new UpdateCheck();
                check.setItem((Object)artifact);
                check.setFile(download.getFile());
                check.setFileValid(false);
                check.setRepository(group.repository);
                check.setPolicy(policy.getUpdatePolicy());
                item.updateCheck = check;
                this.updateCheckManager.checkArtifact(session, check);
                if (!check.isRequired()) {
                    item.result.addException((Exception)check.getException());
                    continue;
                }
            }
            download.setChecksumPolicy(policy.getChecksumPolicy());
            download.setRepositories((List)item.repository.getMirroredRepositories());
            downloads.add(download);
            item.download = download;
        }
        return downloads;
    }
    
    private void evaluateDownloads(final RepositorySystemSession session, final DefaultArtifactResolver.ResolutionGroup group) {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        for (final DefaultArtifactResolver.ResolutionItem item : group.items) {
            final ArtifactDownload download = item.download;
            if (download == null) {
                continue;
            }
            Artifact artifact = download.getArtifact();
            if (download.getException() == null) {
                item.resolved.set(true);
                item.result.setRepository((ArtifactRepository)group.repository);
                try {
                    artifact = artifact.setFile(this.getFile(session, artifact, download.getFile()));
                    item.result.setArtifact(artifact);
                    lrm.add(session, new LocalArtifactRegistration(artifact, group.repository, download.getSupportedContexts()));
                }
                catch (final ArtifactTransferException e) {
                    download.setException(e);
                    item.result.addException((Exception)e);
                }
            }
            else {
                item.result.addException((Exception)download.getException());
            }
            if (item.updateCheck != null) {
                item.updateCheck.setException((RepositoryException)download.getException());
                this.updateCheckManager.touchArtifact(session, (UpdateCheck<Artifact, ArtifactTransferException>)item.updateCheck);
            }
            this.artifactDownloaded(session, download.getTrace(), artifact, group.repository, download.getException());
            if (download.getException() != null) {
                continue;
            }
            this.artifactResolved(session, download.getTrace(), artifact, group.repository, null);
        }
    }
    
    private void artifactResolving(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_RESOLVING);
        event.setTrace(trace);
        event.setArtifact(artifact);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void artifactResolved(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final ArtifactRepository repository, final List<Exception> exceptions) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_RESOLVED);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setRepository(repository);
        event.setExceptions((List)exceptions);
        if (artifact != null) {
            event.setFile(artifact.getFile());
        }
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void artifactDownloading(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final RemoteRepository repository) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_DOWNLOADING);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setRepository((ArtifactRepository)repository);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void artifactDownloaded(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final RemoteRepository repository, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_DOWNLOADED);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setRepository((ArtifactRepository)repository);
        event.setException(exception);
        if (artifact != null) {
            event.setFile(artifact.getFile());
        }
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    static {
        LOGGER = org.slf4j.LoggerFactory.getLogger(DefaultArtifactResolver.class);
    }
}
