/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;

public interface LocalPathPrefixComposer {
    public String getPathPrefixForLocalArtifact(Artifact var1);

    public String getPathPrefixForRemoteArtifact(Artifact var1, RemoteRepository var2);

    public String getPathPrefixForLocalMetadata(Metadata var1);

    public String getPathPrefixForRemoteMetadata(Metadata var1, RemoteRepository var2);
}

