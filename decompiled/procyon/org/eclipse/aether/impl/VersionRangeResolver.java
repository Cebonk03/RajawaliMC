// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface VersionRangeResolver
{
    VersionRangeResult resolveVersionRange(final RepositorySystemSession p0, final VersionRangeRequest p1) throws VersionRangeResolutionException;
}
