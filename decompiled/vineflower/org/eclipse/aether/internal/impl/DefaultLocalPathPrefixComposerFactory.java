package org.eclipse.aether.internal.impl;

import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;

@Singleton
@Named
public final class DefaultLocalPathPrefixComposerFactory extends LocalPathPrefixComposerFactorySupport {
   @Override
   public LocalPathPrefixComposer createComposer(RepositorySystemSession session) {
      return new DefaultLocalPathPrefixComposerFactory.DefaultLocalPathPrefixComposer(
         this.isSplit(session),
         this.getLocalPrefix(session),
         this.isSplitLocal(session),
         this.getRemotePrefix(session),
         this.isSplitRemote(session),
         this.isSplitRemoteRepository(session),
         this.isSplitRemoteRepositoryLast(session),
         this.getReleasesPrefix(session),
         this.getSnapshotsPrefix(session)
      );
   }

   private static class DefaultLocalPathPrefixComposer extends LocalPathPrefixComposerFactorySupport.LocalPathPrefixComposerSupport {
      private DefaultLocalPathPrefixComposer(
         boolean split,
         String localPrefix,
         boolean splitLocal,
         String remotePrefix,
         boolean splitRemote,
         boolean splitRemoteRepository,
         boolean splitRemoteRepositoryLast,
         String releasesPrefix,
         String snapshotsPrefix
      ) {
         super(split, localPrefix, splitLocal, remotePrefix, splitRemote, splitRemoteRepository, splitRemoteRepositoryLast, releasesPrefix, snapshotsPrefix);
      }
   }
}
