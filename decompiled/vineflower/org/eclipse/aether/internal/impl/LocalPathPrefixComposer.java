package org.eclipse.aether.internal.impl;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;

public interface LocalPathPrefixComposer {
   String getPathPrefixForLocalArtifact(Artifact var1);

   String getPathPrefixForRemoteArtifact(Artifact var1, RemoteRepository var2);

   String getPathPrefixForLocalMetadata(Metadata var1);

   String getPathPrefixForRemoteMetadata(Metadata var1, RemoteRepository var2);
}
