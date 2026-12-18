/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;

public interface LocalPathComposer {
    public String getPathForArtifact(Artifact var1, boolean var2);

    public String getPathForMetadata(Metadata var1, String var2);
}

