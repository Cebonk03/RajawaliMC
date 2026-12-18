package org.apache.maven.repository.internal;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.artifact.ArtifactUtils;
import org.apache.maven.artifact.repository.metadata.Versioning;
import org.apache.maven.artifact.repository.metadata.io.xpp3.MetadataXpp3Reader;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositoryEvent.Builder;
import org.eclipse.aether.RepositoryEvent.EventType;
import org.eclipse.aether.impl.MetadataResolver;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.metadata.DefaultMetadata;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.resolution.MetadataRequest;
import org.eclipse.aether.resolution.MetadataResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.util.version.GenericVersionScheme;
import org.eclipse.aether.version.InvalidVersionSpecificationException;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.version.VersionConstraint;
import org.eclipse.aether.version.VersionScheme;
import org.eclipse.aether.version.VersionRange.Bound;

@Named
@Singleton
public class DefaultVersionRangeResolver implements VersionRangeResolver, Service {
   private static final String MAVEN_METADATA_XML = "maven-metadata.xml";
   private MetadataResolver metadataResolver;
   private SyncContextFactory syncContextFactory;
   private RepositoryEventDispatcher repositoryEventDispatcher;

   @Deprecated
   public DefaultVersionRangeResolver() {
   }

   @Inject
   public DefaultVersionRangeResolver(
      MetadataResolver metadataResolver, SyncContextFactory syncContextFactory, RepositoryEventDispatcher repositoryEventDispatcher
   ) {
      this.setMetadataResolver(metadataResolver);
      this.setSyncContextFactory(syncContextFactory);
      this.setRepositoryEventDispatcher(repositoryEventDispatcher);
   }

   @Deprecated
   @Override
   public void initService(ServiceLocator locator) {
      this.setMetadataResolver(locator.getService(MetadataResolver.class));
      this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
      this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
   }

   public DefaultVersionRangeResolver setMetadataResolver(MetadataResolver metadataResolver) {
      this.metadataResolver = Objects.requireNonNull(metadataResolver, "metadataResolver cannot be null");
      return this;
   }

   public DefaultVersionRangeResolver setSyncContextFactory(SyncContextFactory syncContextFactory) {
      this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "syncContextFactory cannot be null");
      return this;
   }

   public DefaultVersionRangeResolver setRepositoryEventDispatcher(RepositoryEventDispatcher repositoryEventDispatcher) {
      this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repositoryEventDispatcher cannot be null");
      return this;
   }

   @Override
   public VersionRangeResult resolveVersionRange(RepositorySystemSession session, VersionRangeRequest request) throws VersionRangeResolutionException {
      VersionRangeResult result = new VersionRangeResult(request);
      VersionScheme versionScheme = new GenericVersionScheme();

      VersionConstraint versionConstraint;
      try {
         versionConstraint = versionScheme.parseVersionConstraint(request.getArtifact().getVersion());
      } catch (InvalidVersionSpecificationException e) {
         result.addException(e);
         throw new VersionRangeResolutionException(result);
      }

      result.setVersionConstraint(versionConstraint);
      if (versionConstraint.getRange() == null) {
         result.addVersion(versionConstraint.getVersion());
      } else {
         Bound lowerBound = versionConstraint.getRange().getLowerBound();
         if (lowerBound != null && lowerBound.equals(versionConstraint.getRange().getUpperBound())) {
            result.addVersion(lowerBound.getVersion());
         } else {
            Map<String, ArtifactRepository> versionIndex = this.getVersions(session, result, request);
            List<Version> versions = new ArrayList<>();

            for (Entry<String, ArtifactRepository> v : versionIndex.entrySet()) {
               try {
                  Version ver = versionScheme.parseVersion(v.getKey());
                  if (versionConstraint.containsVersion(ver)) {
                     versions.add(ver);
                     result.setRepository(ver, v.getValue());
                  }
               } catch (InvalidVersionSpecificationException e) {
                  result.addException(e);
               }
            }

            Collections.sort(versions);
            result.setVersions(versions);
         }
      }

      return result;
   }

   private Map<String, ArtifactRepository> getVersions(RepositorySystemSession session, VersionRangeResult result, VersionRangeRequest request) {
      RequestTrace trace = RequestTrace.newChild(request.getTrace(), request);
      Map<String, ArtifactRepository> versionIndex = new HashMap<>();
      Metadata metadata = new DefaultMetadata(
         request.getArtifact().getGroupId(), request.getArtifact().getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE_OR_SNAPSHOT
      );
      List<MetadataRequest> metadataRequests = new ArrayList<>(request.getRepositories().size());
      metadataRequests.add(new MetadataRequest(metadata, null, request.getRequestContext()));

      for (RemoteRepository repository : request.getRepositories()) {
         MetadataRequest metadataRequest = new MetadataRequest(metadata, repository, request.getRequestContext());
         metadataRequest.setDeleteLocalCopyIfMissing(true);
         metadataRequest.setTrace(trace);
         metadataRequests.add(metadataRequest);
      }

      List<MetadataResult> metadataResults = this.metadataResolver.resolveMetadata(session, metadataRequests);
      WorkspaceReader workspace = session.getWorkspaceReader();
      if (workspace != null) {
         for (String version : workspace.findVersions(request.getArtifact())) {
            versionIndex.put(version, workspace.getRepository());
         }
      }

      for (MetadataResult metadataResult : metadataResults) {
         result.addException(metadataResult.getException());
         ArtifactRepository repository = metadataResult.getRequest().getRepository();
         if (repository == null) {
            repository = session.getLocalRepository();
         }

         Versioning versioning = this.readVersions(session, trace, metadataResult.getMetadata(), repository, result);
         versioning = this.filterVersionsByRepositoryType(versioning, metadataResult.getRequest().getRepository());

         for (String version : versioning.getVersions()) {
            if (!versionIndex.containsKey(version)) {
               versionIndex.put(version, repository);
            }
         }
      }

      return versionIndex;
   }

   private Versioning readVersions(
      RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, VersionRangeResult result
   ) {
      Versioning versioning = null;

      try {
         if (metadata != null) {
            SyncContext syncContext = this.syncContextFactory.newInstance(session, true);

            try {
               syncContext.acquire(null, Collections.singleton(metadata));
               if (metadata.getFile() != null && metadata.getFile().exists()) {
                  InputStream in = new FileInputStream(metadata.getFile());

                  try {
                     versioning = new MetadataXpp3Reader().read(in, false).getVersioning();
                  } catch (Throwable var13) {
                     try {
                        in.close();
                     } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                     }

                     throw var13;
                  }

                  in.close();
               }
            } catch (Throwable var14) {
               if (syncContext != null) {
                  try {
                     syncContext.close();
                  } catch (Throwable var11) {
                     var14.addSuppressed(var11);
                  }
               }

               throw var14;
            }

            if (syncContext != null) {
               syncContext.close();
            }
         }
      } catch (Exception e) {
         this.invalidMetadata(session, trace, metadata, repository, e);
         result.addException(e);
      }

      return versioning != null ? versioning : new Versioning();
   }

   private Versioning filterVersionsByRepositoryType(Versioning versioning, RemoteRepository remoteRepository) {
      if (remoteRepository == null) {
         return versioning;
      }

      Versioning filteredVersions = versioning.clone();

      for (String version : versioning.getVersions()) {
         if (!remoteRepository.getPolicy(ArtifactUtils.isSnapshot(version)).isEnabled()) {
            filteredVersions.removeVersion(version);
         }
      }

      return filteredVersions;
   }

   private void invalidMetadata(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, Exception exception) {
      Builder event = new Builder(session, EventType.METADATA_INVALID);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setException(exception);
      event.setRepository(repository);
      this.repositoryEventDispatcher.dispatch(event.build());
   }
}
