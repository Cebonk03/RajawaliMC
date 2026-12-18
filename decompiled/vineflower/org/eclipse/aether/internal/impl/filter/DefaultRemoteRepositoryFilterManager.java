package org.eclipse.aether.internal.impl.filter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.impl.RemoteRepositoryFilterManager;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilterSource;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter.Result;

@Singleton
@Named
public final class DefaultRemoteRepositoryFilterManager implements RemoteRepositoryFilterManager {
   private static final String INSTANCE_KEY = DefaultRemoteRepositoryFilterManager.class.getName() + ".instance";
   private final Map<String, RemoteRepositoryFilterSource> sources;

   @Deprecated
   public DefaultRemoteRepositoryFilterManager() {
      this.sources = new HashMap<>();
   }

   @Inject
   public DefaultRemoteRepositoryFilterManager(Map<String, RemoteRepositoryFilterSource> sources) {
      this.sources = Objects.requireNonNull(sources);
   }

   @Override
   public RemoteRepositoryFilter getRemoteRepositoryFilter(RepositorySystemSession session) {
      return (RemoteRepositoryFilter)session.getData().computeIfAbsent(INSTANCE_KEY, () -> {
         HashMap<String, RemoteRepositoryFilter> filters = new HashMap<>();

         for (Entry<String, RemoteRepositoryFilterSource> entry : this.sources.entrySet()) {
            RemoteRepositoryFilter filter = entry.getValue().getRemoteRepositoryFilter(session);
            if (filter != null) {
               filters.put(entry.getKey(), filter);
            }
         }

         return !filters.isEmpty() ? new DefaultRemoteRepositoryFilterManager.Participants(filters) : null;
      });
   }

   private static class Consensus implements Result {
      private final boolean accepted;
      private final String reasoning;

      Consensus(Map<String, Result> results) {
         this.accepted = results.values().stream().allMatch(Result::isAccepted);
         this.reasoning = results.values().stream().filter(r -> !r.isAccepted()).map(Result::reasoning).collect(Collectors.joining("; "));
      }

      @Override
      public boolean isAccepted() {
         return this.accepted;
      }

      @Override
      public String reasoning() {
         return this.reasoning;
      }
   }

   private static class Participants implements RemoteRepositoryFilter {
      private final Map<String, RemoteRepositoryFilter> participants;

      private Participants(Map<String, RemoteRepositoryFilter> participants) {
         this.participants = Collections.unmodifiableMap(participants);
      }

      @Override
      public Result acceptArtifact(RemoteRepository remoteRepository, Artifact artifact) {
         return new DefaultRemoteRepositoryFilterManager.Consensus(
            this.participants.entrySet().stream().collect(Collectors.toMap(Entry::getKey, e -> e.getValue().acceptArtifact(remoteRepository, artifact)))
         );
      }

      @Override
      public Result acceptMetadata(RemoteRepository remoteRepository, Metadata metadata) {
         return new DefaultRemoteRepositoryFilterManager.Consensus(
            this.participants.entrySet().stream().collect(Collectors.toMap(Entry::getKey, e -> e.getValue().acceptMetadata(remoteRepository, metadata)))
         );
      }
   }
}
