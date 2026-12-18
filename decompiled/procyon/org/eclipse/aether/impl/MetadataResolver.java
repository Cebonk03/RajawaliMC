// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.resolution.MetadataResult;
import java.util.List;
import org.eclipse.aether.resolution.MetadataRequest;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;

public interface MetadataResolver
{
    List<MetadataResult> resolveMetadata(final RepositorySystemSession p0, final Collection<? extends MetadataRequest> p1);
}
