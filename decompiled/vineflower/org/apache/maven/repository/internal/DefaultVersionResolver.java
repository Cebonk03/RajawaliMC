package org.apache.maven.repository.internal;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.artifact.repository.metadata.Snapshot;
import org.apache.maven.artifact.repository.metadata.SnapshotVersion;
import org.apache.maven.artifact.repository.metadata.Versioning;
import org.apache.maven.artifact.repository.metadata.io.xpp3.MetadataXpp3Reader;
import org.codehaus.plexus.util.StringUtils;
import org.eclipse.aether.RepositoryCache;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.RepositoryEvent.Builder;
import org.eclipse.aether.RepositoryEvent.EventType;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.impl.MetadataResolver;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.impl.VersionResolver;
import org.eclipse.aether.metadata.DefaultMetadata;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.repository.WorkspaceRepository;
import org.eclipse.aether.resolution.MetadataRequest;
import org.eclipse.aether.resolution.MetadataResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.util.ConfigUtils;

@Named
@Singleton
public class DefaultVersionResolver implements VersionResolver, Service {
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
   public DefaultVersionResolver(MetadataResolver metadataResolver, SyncContextFactory syncContextFactory, RepositoryEventDispatcher repositoryEventDispatcher) {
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

   public DefaultVersionResolver setMetadataResolver(MetadataResolver metadataResolver) {
      this.metadataResolver = Objects.requireNonNull(metadataResolver, "metadataResolver cannot be null");
      return this;
   }

   public DefaultVersionResolver setSyncContextFactory(SyncContextFactory syncContextFactory) {
      this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "syncContextFactory cannot be null");
      return this;
   }

   public DefaultVersionResolver setRepositoryEventDispatcher(RepositoryEventDispatcher repositoryEventDispatcher) {
      this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repositoryEventDispatcher cannot be null");
      return this;
   }

   @Override
   public VersionResult resolveVersion(RepositorySystemSession session, VersionRequest request) throws VersionResolutionException {
      RequestTrace trace = RequestTrace.newChild(request.getTrace(), request);
      Artifact artifact = request.getArtifact();
      String version = artifact.getVersion();
      VersionResult result = new VersionResult(request);
      DefaultVersionResolver.Key cacheKey = null;
      RepositoryCache cache = session.getCache();
      if (cache != null && !ConfigUtils.getBoolean(session, false, "aether.versionResolver.noCache")) {
         cacheKey = new DefaultVersionResolver.Key(session, request);
         Object obj = cache.get(session, cacheKey);
         if (obj instanceof DefaultVersionResolver.Record) {
            DefaultVersionResolver.Record record = (DefaultVersionResolver.Record)obj;
            result.setVersion(record.version);
            result.setRepository(this.getRepository(session, request.getRepositories(), record.repoClass, record.repoId));
            return result;
         }
      }

      Metadata metadata;
      if ("RELEASE".equals(version)) {
         metadata = new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE);
      } else if ("LATEST".equals(version)) {
         metadata = new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), "maven-metadata.xml", Metadata.Nature.RELEASE_OR_SNAPSHOT);
      } else if (version.endsWith("SNAPSHOT")) {
         WorkspaceReader workspace = session.getWorkspaceReader();
         if (workspace != null && workspace.findVersions(artifact).contains(version)) {
            metadata = null;
            result.setRepository(workspace.getRepository());
         } else {
            metadata = new DefaultMetadata(artifact.getGroupId(), artifact.getArtifactId(), version, "maven-metadata.xml", Metadata.Nature.SNAPSHOT);
         }
      } else {
         metadata = null;
      }

      if (metadata == null) {
         result.setVersion(version);
      } else {
         List<MetadataRequest> metadataReqs = new ArrayList<>(request.getRepositories().size());
         metadataReqs.add(new MetadataRequest(metadata, null, request.getRequestContext()));

         for (RemoteRepository repository : request.getRepositories()) {
            MetadataRequest metadataRequest = new MetadataRequest(metadata, repository, request.getRequestContext());
            metadataRequest.setDeleteLocalCopyIfMissing(true);
            metadataRequest.setFavorLocalRepository(true);
            metadataRequest.setTrace(trace);
            metadataReqs.add(metadataRequest);
         }

         List<MetadataResult> metadataResults = this.metadataResolver.resolveMetadata(session, metadataReqs);
         Map<String, DefaultVersionResolver.VersionInfo> infos = new HashMap<>();

         for (MetadataResult metadataResult : metadataResults) {
            result.addException(metadataResult.getException());
            ArtifactRepository repository = metadataResult.getRequest().getRepository();
            if (repository == null) {
               repository = session.getLocalRepository();
            }

            Versioning v = this.readVersions(session, trace, metadataResult.getMetadata(), repository, result);
            this.merge(artifact, infos, v, repository);
         }

         if ("RELEASE".equals(version)) {
            this.resolve(result, infos, "RELEASE");
         } else if ("LATEST".equals(version)) {
            if (!this.resolve(result, infos, "LATEST")) {
               this.resolve(result, infos, "RELEASE");
            }

            if (result.getVersion() != null && result.getVersion().endsWith("SNAPSHOT")) {
               VersionRequest subRequest = new VersionRequest();
               subRequest.setArtifact(artifact.setVersion(result.getVersion()));
               if (result.getRepository() instanceof RemoteRepository) {
                  RemoteRepository r = (RemoteRepository)result.getRepository();
                  subRequest.setRepositories(Collections.singletonList(r));
               } else {
                  subRequest.setRepositories(request.getRepositories());
               }

               VersionResult subResult = this.resolveVersion(session, subRequest);
               result.setVersion(subResult.getVersion());
               result.setRepository(subResult.getRepository());

               for (Exception exception : subResult.getExceptions()) {
                  result.addException(exception);
               }
            }
         } else {
            String key = "SNAPSHOT" + this.getKey(artifact.getClassifier(), artifact.getExtension());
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
         cache.put(session, cacheKey, new DefaultVersionResolver.Record(result.getVersion(), result.getRepository()));
      }

      return result;
   }

   private boolean resolve(VersionResult result, Map<String, DefaultVersionResolver.VersionInfo> infos, String key) {
      DefaultVersionResolver.VersionInfo info = infos.get(key);
      if (info != null) {
         result.setVersion(info.version);
         result.setRepository(info.repository);
      }

      return info != null;
   }

   private Versioning readVersions(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, VersionResult result) {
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
                     if (versioning != null
                        && repository instanceof LocalRepository
                        && versioning.getSnapshot() != null
                        && versioning.getSnapshot().getBuildNumber() > 0) {
                        Versioning repaired = new Versioning();
                        repaired.setLastUpdated(versioning.getLastUpdated());
                        repaired.setSnapshot(new Snapshot());
                        repaired.getSnapshot().setLocalCopy(true);
                        versioning = repaired;
                        throw new IOException(
                           "Snapshot information corrupted with remote repository data, please verify that no remote repository uses the id '"
                              + repository.getId()
                              + "'"
                        );
                     }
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

   private void invalidMetadata(RepositorySystemSession session, RequestTrace trace, Metadata metadata, ArtifactRepository repository, Exception exception) {
      Builder event = new Builder(session, EventType.METADATA_INVALID);
      event.setTrace(trace);
      event.setMetadata(metadata);
      event.setException(exception);
      event.setRepository(repository);
      this.repositoryEventDispatcher.dispatch(event.build());
   }

   private void merge(Artifact artifact, Map<String, DefaultVersionResolver.VersionInfo> infos, Versioning versioning, ArtifactRepository repository) {
      if (StringUtils.isNotEmpty(versioning.getRelease())) {
         this.merge("RELEASE", infos, versioning.getLastUpdated(), versioning.getRelease(), repository);
      }

      if (StringUtils.isNotEmpty(versioning.getLatest())) {
         this.merge("LATEST", infos, versioning.getLastUpdated(), versioning.getLatest(), repository);
      }

      for (SnapshotVersion sv : versioning.getSnapshotVersions()) {
         if (StringUtils.isNotEmpty(sv.getVersion())) {
            String key = this.getKey(sv.getClassifier(), sv.getExtension());
            this.merge("SNAPSHOT" + key, infos, sv.getUpdated(), sv.getVersion(), repository);
         }
      }

      Snapshot snapshot = versioning.getSnapshot();
      if (snapshot != null && versioning.getSnapshotVersions().isEmpty()) {
         String version = artifact.getVersion();
         if (snapshot.getTimestamp() != null && snapshot.getBuildNumber() > 0) {
            String qualifier = snapshot.getTimestamp() + '-' + snapshot.getBuildNumber();
            version = version.substring(0, version.length() - "SNAPSHOT".length()) + qualifier;
         }

         this.merge("SNAPSHOT", infos, versioning.getLastUpdated(), version, repository);
      }
   }

   private void merge(String key, Map<String, DefaultVersionResolver.VersionInfo> infos, String timestamp, String version, ArtifactRepository repository) {
      DefaultVersionResolver.VersionInfo info = infos.get(key);
      if (info == null) {
         info = new DefaultVersionResolver.VersionInfo(timestamp, version, repository);
         infos.put(key, info);
      } else if (info.isOutdated(timestamp)) {
         info.version = version;
         info.repository = repository;
         info.timestamp = timestamp;
      }
   }

   private void merge(Map<String, DefaultVersionResolver.VersionInfo> infos, String srcKey, String dstKey) {
      DefaultVersionResolver.VersionInfo srcInfo = infos.get(srcKey);
      DefaultVersionResolver.VersionInfo dstInfo = infos.get(dstKey);
      if (dstInfo == null || srcInfo != null && dstInfo.isOutdated(srcInfo.timestamp) && srcInfo.repository != dstInfo.repository) {
         infos.put(dstKey, srcInfo);
      }
   }

   private String getKey(String classifier, String extension) {
      return StringUtils.clean(classifier) + ':' + StringUtils.clean(extension);
   }

   private ArtifactRepository getRepository(RepositorySystemSession session, List<RemoteRepository> repositories, Class<?> repoClass, String repoId) {
      if (repoClass != null) {
         if (WorkspaceRepository.class.isAssignableFrom(repoClass)) {
            return session.getWorkspaceReader().getRepository();
         }

         if (LocalRepository.class.isAssignableFrom(repoClass)) {
            return session.getLocalRepository();
         }

         for (RemoteRepository repository : repositories) {
            if (repoId.equals(repository.getId())) {
               return repository;
            }
         }
      }

      return null;
   }

   private boolean isSafelyCacheable(RepositorySystemSession session, Artifact artifact) {
      WorkspaceReader workspace = session.getWorkspaceReader();
      if (workspace == null) {
         return true;
      }

      Artifact pomArtifact = ArtifactDescriptorUtils.toPomArtifact(artifact);
      return workspace.findArtifact(pomArtifact) == null;
   }

   private static class Key {
      private final String groupId;
      private final String artifactId;
      private final String classifier;
      private final String extension;
      private final String version;
      private final String context;
      private final File localRepo;
      private final WorkspaceRepository workspace;
      private final List<RemoteRepository> repositories;
      private final int hashCode;

      Key(RepositorySystemSession session, VersionRequest request) {
         Artifact artifact = request.getArtifact();
         this.groupId = artifact.getGroupId();
         this.artifactId = artifact.getArtifactId();
         this.classifier = artifact.getClassifier();
         this.extension = artifact.getExtension();
         this.version = artifact.getVersion();
         this.localRepo = session.getLocalRepository().getBasedir();
         WorkspaceReader reader = session.getWorkspaceReader();
         this.workspace = reader != null ? reader.getRepository() : null;
         this.repositories = new ArrayList<>(request.getRepositories().size());
         boolean repoMan = false;

         for (RemoteRepository repository : request.getRepositories()) {
            if (repository.isRepositoryManager()) {
               repoMan = true;
               this.repositories.addAll(repository.getMirroredRepositories());
            } else {
               this.repositories.add(repository);
            }
         }

         this.context = repoMan ? request.getRequestContext() : "";
         int hash = 17;
         hash = hash * 31 + this.groupId.hashCode();
         hash = hash * 31 + this.artifactId.hashCode();
         hash = hash * 31 + this.classifier.hashCode();
         hash = hash * 31 + this.extension.hashCode();
         hash = hash * 31 + this.version.hashCode();
         hash = hash * 31 + this.localRepo.hashCode();
         hash = hash * 31 + this.repositories.hashCode();
         this.hashCode = hash;
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else if (obj != null && this.getClass().equals(obj.getClass())) {
            DefaultVersionResolver.Key that = (DefaultVersionResolver.Key)obj;
            return this.artifactId.equals(that.artifactId)
               && this.groupId.equals(that.groupId)
               && this.classifier.equals(that.classifier)
               && this.extension.equals(that.extension)
               && this.version.equals(that.version)
               && this.context.equals(that.context)
               && this.localRepo.equals(that.localRepo)
               && Objects.equals(this.workspace, that.workspace)
               && this.repositories.equals(that.repositories);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return this.hashCode;
      }
   }

   private static class Record {
      final String version;
      final String repoId;
      final Class<?> repoClass;

      Record(String version, ArtifactRepository repository) {
         this.version = version;
         if (repository != null) {
            this.repoId = repository.getId();
            this.repoClass = repository.getClass();
         } else {
            this.repoId = null;
            this.repoClass = null;
         }
      }
   }

   private static class VersionInfo {
      String timestamp;
      String version;
      ArtifactRepository repository;

      VersionInfo(String timestamp, String version, ArtifactRepository repository) {
         this.timestamp = timestamp != null ? timestamp : "";
         this.version = version;
         this.repository = repository;
      }

      boolean isOutdated(String timestamp) {
         return timestamp != null && timestamp.compareTo(this.timestamp) > 0;
      }
   }
}
