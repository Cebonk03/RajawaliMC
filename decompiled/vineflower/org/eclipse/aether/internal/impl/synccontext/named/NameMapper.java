package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;

public interface NameMapper {
   boolean isFileSystemFriendly();

   Collection<String> nameLocks(RepositorySystemSession var1, Collection<? extends Artifact> var2, Collection<? extends Metadata> var3);
}
