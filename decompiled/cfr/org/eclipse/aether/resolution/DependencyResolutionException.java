/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.resolution;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.resolution.DependencyResult;

public class DependencyResolutionException
extends RepositoryException {
    private final transient DependencyResult result;
    private static transient /* synthetic */ String SmygIFuFdG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DependencyResolutionException(DependencyResult result, Throwable cause) {
        super(DependencyResolutionException.getMessage(cause), cause);
        this.result = result;
    }

    public DependencyResolutionException(DependencyResult result, String message, Throwable cause) {
        super(message, cause);
        this.result = result;
    }

    private static String getMessage(Throwable cause) {
        String msg = null;
        if (cause != null) {
            msg = cause.getMessage();
        }
        if (msg == null || msg.isEmpty()) {
            msg = "Could not resolve transitive dependencies";
        }
        return msg;
    }

    public DependencyResult getResult() {
        return this.result;
    }
}

