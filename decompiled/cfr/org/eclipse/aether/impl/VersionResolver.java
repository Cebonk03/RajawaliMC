/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;

public interface VersionResolver {
    public VersionResult resolveVersion(RepositorySystemSession var1, VersionRequest var2) throws VersionResolutionException;
}

