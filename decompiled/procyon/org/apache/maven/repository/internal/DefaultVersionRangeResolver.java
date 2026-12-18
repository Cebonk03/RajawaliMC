// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.eclipse.aether.RepositoryEvent;
import org.apache.maven.artifact.ArtifactUtils;
import java.io.InputStream;
import org.eclipse.aether.SyncContext;
import org.apache.maven.artifact.repository.metadata.io.xpp3.MetadataXpp3Reader;
import java.io.FileInputStream;
import org.apache.maven.artifact.repository.metadata.Versioning;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.resolution.MetadataResult;
import java.util.Collection;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.MetadataRequest;
import org.eclipse.aether.metadata.DefaultMetadata;
import org.eclipse.aether.metadata.Metadata;
import java.util.HashMap;
import org.eclipse.aether.RequestTrace;
import java.util.Iterator;
import org.eclipse.aether.version.VersionRange;
import org.eclipse.aether.version.VersionConstraint;
import org.eclipse.aether.version.VersionScheme;
import java.util.List;
import java.util.Collections;
import org.eclipse.aether.repository.ArtifactRepository;
import java.util.Map;
import org.eclipse.aether.version.Version;
import java.util.ArrayList;
import org.eclipse.aether.version.InvalidVersionSpecificationException;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.util.version.GenericVersionScheme;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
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
import org.eclipse.aether.impl.VersionRangeResolver;

@Named
@Singleton
public class DefaultVersionRangeResolver implements VersionRangeResolver, Service
{
    private static final String MAVEN_METADATA_XML = "maven-metadata.xml";
    private MetadataResolver metadataResolver;
    private SyncContextFactory syncContextFactory;
    private RepositoryEventDispatcher repositoryEventDispatcher;
    
    @Deprecated
    public DefaultVersionRangeResolver() {
    }
    
    @Inject
    public DefaultVersionRangeResolver(final MetadataResolver metadataResolver, final SyncContextFactory syncContextFactory, final RepositoryEventDispatcher repositoryEventDispatcher) {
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
    
    public DefaultVersionRangeResolver setMetadataResolver(final MetadataResolver metadataResolver) {
        this.metadataResolver = Objects.requireNonNull(metadataResolver, "metadataResolver cannot be null");
        return this;
    }
    
    public DefaultVersionRangeResolver setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "syncContextFactory cannot be null");
        return this;
    }
    
    public DefaultVersionRangeResolver setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repositoryEventDispatcher cannot be null");
        return this;
    }
    
    @Override
    public VersionRangeResult resolveVersionRange(final RepositorySystemSession session, final VersionRangeRequest request) throws VersionRangeResolutionException {
        final VersionRangeResult result = new VersionRangeResult(request);
        final VersionScheme versionScheme = (VersionScheme)new GenericVersionScheme();
        VersionConstraint versionConstraint;
        try {
            versionConstraint = versionScheme.parseVersionConstraint(request.getArtifact().getVersion());
        }
        catch (final InvalidVersionSpecificationException e) {
            result.addException((Exception)e);
            throw new VersionRangeResolutionException(result);
        }
        result.setVersionConstraint(versionConstraint);
        if (versionConstraint.getRange() == null) {
            result.addVersion(versionConstraint.getVersion());
        }
        else {
            final VersionRange.Bound lowerBound = versionConstraint.getRange().getLowerBound();
            if (lowerBound != null && lowerBound.equals((Object)versionConstraint.getRange().getUpperBound())) {
                result.addVersion(lowerBound.getVersion());
            }
            else {
                final Map<String, ArtifactRepository> versionIndex = this.getVersions(session, result, request);
                final List<Version> versions = new ArrayList<Version>();
                for (final Map.Entry<String, ArtifactRepository> v : versionIndex.entrySet()) {
                    try {
                        final Version ver = versionScheme.parseVersion(v.getKey());
                        if (!versionConstraint.containsVersion(ver)) {
                            continue;
                        }
                        versions.add(ver);
                        result.setRepository(ver, (ArtifactRepository)v.getValue());
                    }
                    catch (final InvalidVersionSpecificationException e2) {
                        result.addException((Exception)e2);
                    }
                }
                Collections.sort(versions);
                result.setVersions((List)versions);
            }
        }
        return result;
    }
    
    private Map<String, ArtifactRepository> getVersions(final RepositorySystemSession session, final VersionRangeResult result, final VersionRangeRequest request) {
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final Map<String, ArtifactRepository> versionIndex = new HashMap<String, ArtifactRepository>();
        final Metadata metadata = (Metadata)new DefaultMetadata(request.getArtifact().getGroupId(), request.getArtifact().getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE_OR_SNAPSHOT);
        final List<MetadataRequest> metadataRequests = new ArrayList<MetadataRequest>(request.getRepositories().size());
        metadataRequests.add(new MetadataRequest(metadata, (RemoteRepository)null, request.getRequestContext()));
        for (final RemoteRepository repository : request.getRepositories()) {
            final MetadataRequest metadataRequest = new MetadataRequest(metadata, repository, request.getRequestContext());
            metadataRequest.setDeleteLocalCopyIfMissing(true);
            metadataRequest.setTrace(trace);
            metadataRequests.add(metadataRequest);
        }
        final List<MetadataResult> metadataResults = this.metadataResolver.resolveMetadata(session, metadataRequests);
        final WorkspaceReader workspace = session.getWorkspaceReader();
        if (workspace != null) {
            final List<String> versions = workspace.findVersions(request.getArtifact());
            for (final String version : versions) {
                versionIndex.put(version, (ArtifactRepository)workspace.getRepository());
            }
        }
        for (final MetadataResult metadataResult : metadataResults) {
            result.addException(metadataResult.getException());
            ArtifactRepository repository2 = metadataResult.getRequest().getRepository();
            if (repository2 == null) {
                repository2 = session.getLocalRepository();
            }
            Versioning versioning = this.readVersions(session, trace, metadataResult.getMetadata(), repository2, result);
            versioning = this.filterVersionsByRepositoryType(versioning, metadataResult.getRequest().getRepository());
            for (final String version2 : versioning.getVersions()) {
                if (!versionIndex.containsKey(version2)) {
                    versionIndex.put(version2, repository2);
                }
            }
        }
        return versionIndex;
    }
    
    private Versioning readVersions(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final VersionRangeResult result) {
        Versioning versioning = null;
        try {
            if (metadata != null) {
                try (final SyncContext syncContext = this.syncContextFactory.newInstance(session, true)) {
                    syncContext.acquire((Collection)null, (Collection)Collections.singleton(metadata));
                    if (metadata.getFile() != null && metadata.getFile().exists()) {
                        try (final InputStream in = new FileInputStream(metadata.getFile())) {
                            versioning = new MetadataXpp3Reader().read(in, false).getVersioning();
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
    
    private Versioning filterVersionsByRepositoryType(final Versioning versioning, final RemoteRepository remoteRepository) {
        if (remoteRepository == null) {
            return versioning;
        }
        final Versioning filteredVersions = versioning.clone();
        for (final String version : versioning.getVersions()) {
            if (!remoteRepository.getPolicy(ArtifactUtils.isSnapshot(version)).isEnabled()) {
                filteredVersions.removeVersion(version);
            }
        }
        return filteredVersions;
    }
    
    private void invalidMetadata(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final ArtifactRepository repository, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_INVALID);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setException(exception);
        event.setRepository(repository);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
}
