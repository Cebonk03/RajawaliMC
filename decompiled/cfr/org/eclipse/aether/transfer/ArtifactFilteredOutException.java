/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transfer;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.transfer.ArtifactNotFoundException;

public class ArtifactFilteredOutException
extends ArtifactNotFoundException {
    private static transient /* synthetic */ String BhVpycBSql = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ArtifactFilteredOutException(Artifact artifact, RemoteRepository repository, String message) {
        super(artifact, repository, message);
    }
}

