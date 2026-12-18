package org.eclipse.aether.transfer;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.repository.RemoteRepository;

public class ArtifactFilteredOutException extends ArtifactNotFoundException {
   public ArtifactFilteredOutException(Artifact artifact, RemoteRepository repository, String message) {
      super(artifact, repository, message);
   }
}
