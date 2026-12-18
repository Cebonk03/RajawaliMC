/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transform;

import java.util.Collection;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.transform.FileTransformer;

@Deprecated
public interface FileTransformerManager {
    public Collection<FileTransformer> getTransformersForArtifact(Artifact var1);
}

