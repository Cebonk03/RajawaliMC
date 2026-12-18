// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.resolution.VersionRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface VersionResolver
{
    VersionResult resolveVersion(final RepositorySystemSession p0, final VersionRequest p1) throws VersionResolutionException;
}
