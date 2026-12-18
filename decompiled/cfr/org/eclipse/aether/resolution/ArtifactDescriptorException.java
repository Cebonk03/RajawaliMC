/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.resolution;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;

public class ArtifactDescriptorException
extends RepositoryException {
    private final transient ArtifactDescriptorResult result;
    private static transient /* synthetic */ String McTUMKBHBY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ArtifactDescriptorException(ArtifactDescriptorResult result) {
        super("Failed to read artifact descriptor" + (result != null ? " for " + result.getRequest().getArtifact() : ""), ArtifactDescriptorException.getCause(result));
        this.result = result;
    }

    public ArtifactDescriptorException(ArtifactDescriptorResult result, String message) {
        super(message, ArtifactDescriptorException.getCause(result));
        this.result = result;
    }

    public ArtifactDescriptorException(ArtifactDescriptorResult result, String message, Throwable cause) {
        super(message, cause);
        this.result = result;
    }

    public ArtifactDescriptorResult getResult() {
        return this.result;
    }

    private static Throwable getCause(ArtifactDescriptorResult result) {
        Throwable cause = null;
        if (result != null && !result.getExceptions().isEmpty()) {
            cause = result.getExceptions().get(0);
        }
        return cause;
    }
}

