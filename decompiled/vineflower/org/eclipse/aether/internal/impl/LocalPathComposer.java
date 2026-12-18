package org.eclipse.aether.internal.impl;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;

public interface LocalPathComposer {
   String getPathForArtifact(Artifact var1, boolean var2);

   String getPathForMetadata(Metadata var1, String var2);
}
