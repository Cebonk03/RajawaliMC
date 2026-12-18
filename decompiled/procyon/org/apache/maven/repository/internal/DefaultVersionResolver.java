// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.eclipse.aether.repository.WorkspaceRepository;
import org.apache.maven.artifact.repository.metadata.SnapshotVersion;
import org.eclipse.aether.RepositoryEvent;
import java.io.InputStream;
import org.eclipse.aether.SyncContext;
import java.io.IOException;
import org.apache.maven.artifact.repository.metadata.Snapshot;
import org.eclipse.aether.repository.LocalRepository;
import org.apache.maven.artifact.repository.metadata.io.xpp3.MetadataXpp3Reader;
import java.io.FileInputStream;
import org.apache.maven.artifact.repository.metadata.Versioning;
import java.util.Map;
import java.util.Iterator;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.RepositoryCache;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.codehaus.plexus.util.StringUtils;
import java.util.Collections;
import org.eclipse.aether.resolution.MetadataResult;
import java.util.HashMap;
import java.util.Collection;
import org.eclipse.aether.resolution.MetadataRequest;
import java.util.ArrayList;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.metadata.DefaultMetadata;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.MetadataResolver;
import javax.inject.Singleton;
import javax.inject.Named;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.VersionResolver;

@Named
@Singleton
public class DefaultVersionResolver implements VersionResolver, Service
{
    private static final String MAVEN_METADATA_XML = "maven-metadata.xml";
    private static final String RELEASE = "RELEASE";
    private static final String LATEST = "LATEST";
    private static final String SNAPSHOT = "SNAPSHOT";
    private MetadataResolver metadataResolver;
    private SyncContextFactory syncContextFactory;
    private RepositoryEventDispatcher repositoryEventDispatcher;
    
    @Deprecated
    public DefaultVersionResolver() {
    }
    
    @Inject
    public DefaultVersionResolver(final MetadataResolver metadataResolver, final SyncContextFactory syncContextFactory, final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.setMetadataResolver(metadataResolver);
        this.setSyncContextFactory(syncContextFactory);
        this.setRepositoryEventDispatcher(repositoryEventDispatcher);
    }
    
    @Deprecated
    @Override
    public void initService(final ServiceLocator locator) {
        this.setMetadataResolver(locator.getService(MetadataResolver.class));
        this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
        this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
    }
    
    public DefaultVersionResolver setMetadataResolver(final MetadataResolver metadataResolver) {
        this.metadataResolver = Objects.requireNonNull(metadataResolver, "metadataResolver cannot be null");
        return this;
    }
    
    public DefaultVersionResolver setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "syncContextFactory cannot be null");
        return this;
    }
    
    public DefaultVersionResolver setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repositoryEventDispatcher cannot be null");
        return this;
    }
    
    @Override
    public VersionResult resolveVersion(final RepositorySystemSession session, final VersionRequest request) throws VersionResolutionException {
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final Artifact artifact = request.getArtifact();
        final String version = artifact.getVersion();
        final VersionResult result = new VersionResult(request);
        DefaultVersionResolver.Key cacheKey = null;
        final RepositoryCache cache = session.getCache();
        if (cache != null && !ConfigUtils.getBoolean(session, false, "aether.versionResolver.noCache")) {
            cacheKey = new DefaultVersionResolver.Key(session, request);
            final Object obj = cache.get(session, (Object)cacheKey);
            if (obj instanceof DefaultVersionResolver.Record) {
                final DefaultVersionResolver.Record record = (DefaultVersionResolver.Record)obj;
                result.setVersion(record.version);
                result.setRepository(this.getRepository(session, request.getRepositories(), record.repoClass, record.repoId));
                return result;
            }
        }
        Metadata metadata;
        if ("RELEASE".equals(version)) {
            metadata = (Metadata)new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE);
        }
        else if ("LATEST".equals(version)) {
            metadata = (Metadata)new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE_OR_SNAPSHOT);
        }
        else if (version.endsWith("SNAPSHOT")) {
            final WorkspaceReader workspace = session.getWorkspaceReader();
            if (workspace != null && workspace.findVersions(artifact).contains(version)) {
                metadata = null;
                result.setRepository((ArtifactRepository)workspace.getRepository());
            }
            else {
                metadata = (Metadata)new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), version, "maven-metadata.xml", Metadata.Nature.SNAPSHOT);
            }
        }
        else {
            metadata = null;
        }
        if (metadata == null) {
            result.setVersion(version);
        }
        else {
            final List<MetadataRequest> metadataReqs = new ArrayList<MetadataRequest>(request.getRepositories().size());
            metadataReqs.add(new MetadataRequest(metadata, (RemoteRepository)null, request.getRequestContext()));
            for (final RemoteRepository repository : request.getRepositories()) {
                final MetadataRequest metadataRequest = new MetadataRequest(metadata, repository, request.getRequestContext());
                metadataRequest.setDeleteLocalCopyIfMissing(true);
                metadataRequest.setFavorLocalRepository(true);
                metadataRequest.setTrace(trace);
                metadataReqs.add(metadataRequest);
            }
            final List<MetadataResult> metadataResults = this.metadataResolver.resolveMetadata(session, metadataReqs);
            final Map<String, DefaultVersionResolver.VersionInfo> infos = new HashMap<String, DefaultVersionResolver.VersionInfo>();
            for (final MetadataResult metadataResult : metadataResults) {
                result.addException(metadataResult.getException());
                ArtifactRepository repository2 = metadataResult.getRequest().getRepository();
                if (repository2 == null) {
                    repository2 = session.getLocalRepository();
                }
                final Versioning v = this.readVersions(session, trace, metadataResult.getMetadata(), repository2, result);
                this.merge(artifact, infos, v, repository2);
            }
            if ("RELEASE".equals(version)) {
                this.resolve(result, infos, "RELEASE");
            }
            else if ("LATEST".equals(version)) {
                if (!this.resolve(result, infos, "LATEST")) {
                    this.resolve(result, infos, "RELEASE");
                }
                if (result.getVersion() != null && result.getVersion().endsWith("SNAPSHOT")) {
                    final VersionRequest subRequest = new VersionRequest();
                    subRequest.setArtifact(artifact.setVersion(result.getVersion()));
                    if (result.getRepository() instanceof RemoteRepository) {
                        final RemoteRepository r = (RemoteRepository)result.getRepository();
                        subRequest.setRepositories((List)Collections.singletonList(r));
                    }
                    else {
                        subRequest.setRepositories(request.getRepositories());
                    }
                    final VersionResult subResult = this.resolveVersion(session, subRequest);
                    result.setVersion(subResult.getVersion());
                    result.setRepository(subResult.getRepository());
                    for (final Exception exception : subResult.getExceptions()) {
                        result.addException(exception);
                    }
                }
            }
            else {
                final String key = "SNAPSHOT" + this.getKey(artifact.getClassifier(), artifact.getExtension());
                this.merge(infos, "SNAPSHOT", key);
                if (!this.resolve(result, infos, key)) {
                    result.setVersion(version);
                }
            }
            if (StringUtils.isEmpty(result.getVersion())) {
                throw new VersionResolutionException(result);
            }
        }
        if (cacheKey != null && metadata != null && this.isSafelyCacheable(session, artifact)) {
            cache.put(session, (Object)cacheKey, (Object)new DefaultVersionResolver.Record(result.getVersion(), result.getRepository()));
        }
        return result;
    }
    
    private boolean resolve(final VersionResult result, final Map<String, DefaultVersionResolver.VersionInfo> infos, final String key) {
        final DefaultVersionResolver.VersionInfo info = infos.get(key);
        if (info != null) {
            result.setVersion(info.version);
            result.setRepository(info.repository);
        }
        return info != null;
    }
    
    private Versioning readVersions(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final VersionResult result) {
        Versioning versioning = null;
        try {
            if (metadata != null) {
                try (final SyncContext syncContext = this.syncContextFactory.newInstance(session, true)) {
                    syncContext.acquire((Collection)null, (Collection)Collections.singleton(metadata));
                    if (metadata.getFile() != null && metadata.getFile().exists()) {
                        try (final InputStream in = new FileInputStream(metadata.getFile())) {
                            versioning = new MetadataXpp3Reader().read(in, false).getVersioning();
                            if (versioning != null && repository instanceof LocalRepository && versioning.getSnapshot() != null && versioning.getSnapshot().getBuildNumber() > 0) {
                                final Versioning repaired = new Versioning();
                                repaired.setLastUpdated(versioning.getLastUpdated());
                                repaired.setSnapshot(new Snapshot());
                                repaired.getSnapshot().setLocalCopy(true);
                                versioning = repaired;
                                throw new IOException("Snapshot information corrupted with remote repository data, please verify that no remote repository uses the id '" + repository.getId() + "'");
                            }
                        }
                    }
                }
            }
        }
        catch (final Exception e) {
            this.invalidMetadata(session, trace, metadata, repository, e);
            result.addException(e);
        }
        return (versioning != null) ? versioning : new Versioning();
    }
    
    private void invalidMetadata(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_INVALID);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setException(exception);
        event.setRepository(repository);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void merge(final Artifact artifact, final Map<String, DefaultVersionResolver.VersionInfo> infos, final Versioning versioning, final ArtifactRepository repository) {
        if (StringUtils.isNotEmpty(versioning.getRelease())) {
            this.merge("RELEASE", infos, versioning.getLastUpdated(), versioning.getRelease(), repository);
        }
        if (StringUtils.isNotEmpty(versioning.getLatest())) {
            this.merge("LATEST", infos, versioning.getLastUpdated(), versioning.getLatest(), repository);
        }
        for (final SnapshotVersion sv : versioning.getSnapshotVersions()) {
            if (StringUtils.isNotEmpty(sv.getVersion())) {
                final String key = this.getKey(sv.getClassifier(), sv.getExtension());
                this.merge("SNAPSHOT" + key, infos, sv.getUpdated(), sv.getVersion(), repository);
            }
        }
        final Snapshot snapshot = versioning.getSnapshot();
        if (snapshot != null && versioning.getSnapshotVersions().isEmpty()) {
            String version = artifact.getVersion();
            if (snapshot.getTimestamp() != null && snapshot.getBuildNumber() > 0) {
                final String qualifier = snapshot.getTimestamp() + '-' + snapshot.getBuildNumber();
                version = version.substring(0, version.length() - "SNAPSHOT".length()) + qualifier;
            }
            this.merge("SNAPSHOT", infos, versioning.getLastUpdated(), version, repository);
        }
    }
    
    private void merge(final String key, final Map<String, DefaultVersionResolver.VersionInfo> infos, final String timestamp, final String version, final ArtifactRepository repository) {
        DefaultVersionResolver.VersionInfo info = infos.get(key);
        if (info == null) {
            info = new DefaultVersionResolver.VersionInfo(timestamp, version, repository);
            infos.put(key, info);
        }
        else if (info.isOutdated(timestamp)) {
            info.version = version;
            info.repository = repository;
            info.timestamp = timestamp;
        }
    }
    
    private void merge(final Map<String, DefaultVersionResolver.VersionInfo> infos, final String srcKey, final String dstKey) {
        final DefaultVersionResolver.VersionInfo srcInfo = infos.get(srcKey);
        final DefaultVersionResolver.VersionInfo dstInfo = infos.get(dstKey);
        if (dstInfo == null || (srcInfo != null && dstInfo.isOutdated(srcInfo.timestamp) && srcInfo.repository != dstInfo.repository)) {
            infos.put(dstKey, srcInfo);
        }
    }
    
    private String getKey(final String classifier, final String extension) {
        return StringUtils.clean(classifier) + ':' + StringUtils.clean(extension);
    }
    
    private ArtifactRepository getRepository(final RepositorySystemSession session, final List<RemoteRepository> repositories, final Class<?> repoClass, final String repoId) {
        if (repoClass != null) {
            if (WorkspaceRepository.class.isAssignableFrom(repoClass)) {
                return (ArtifactRepository)session.getWorkspaceReader().getRepository();
            }
            if (LocalRepository.class.isAssignableFrom(repoClass)) {
                return session.getLocalRepository();
            }
            for (final RemoteRepository repository : repositories) {
                if (repoId.equals(repository.getId())) {
                    return repository;
                }
            }
        }
        return null;
    }
    
    private boolean isSafelyCacheable(final RepositorySystemSession session, final Artifact artifact) {
        final WorkspaceReader workspace = session.getWorkspaceReader();
        if (workspace == null) {
            return true;
        }
        final Artifact pomArtifact = ArtifactDescriptorUtils.toPomArtifact(artifact);
        return workspace.findArtifact(pomArtifact) == null;
    }
}
