// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transform;

import java.util.Collection;
import org.eclipse.aether.artifact.Artifact;

@Deprecated
public interface FileTransformerManager
{
    Collection<FileTransformer> getTransformersForArtifact(final Artifact p0);
}
