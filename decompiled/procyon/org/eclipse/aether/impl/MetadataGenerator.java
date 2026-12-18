// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;

public interface MetadataGenerator
{
    Collection<? extends Metadata> prepare(final Collection<? extends Artifact> p0);
    
    Artifact transformArtifact(final Artifact p0);
    
    Collection<? extends Metadata> finish(final Collection<? extends Artifact> p0);
}
