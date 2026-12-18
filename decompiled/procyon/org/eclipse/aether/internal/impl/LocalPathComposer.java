// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;

public interface LocalPathComposer
{
    String getPathForArtifact(final Artifact p0, final boolean p1);
    
    String getPathForMetadata(final Metadata p0, final String p1);
}
