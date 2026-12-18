package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collection;
import java.util.Collections;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;

public class StaticNameMapper implements NameMapper {
   @Override
   public boolean isFileSystemFriendly() {
      return true;
   }

   @Override
   public Collection<String> nameLocks(RepositorySystemSession session, Collection<? extends Artifact> artifacts, Collection<? extends Metadata> metadatas) {
      if (artifacts != null && !artifacts.isEmpty()) {
         return Collections.singletonList("static-artifact");
      } else {
         return metadatas != null && !metadatas.isEmpty() ? Collections.singletonList("static-metadata") : Collections.emptyList();
      }
   }
}
