/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import java.util.Collection;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;

public interface MetadataGenerator {
    public Collection<? extends Metadata> prepare(Collection<? extends Artifact> var1);

    public Artifact transformArtifact(Artifact var1);

    public Collection<? extends Metadata> finish(Collection<? extends Artifact> var1);
}

