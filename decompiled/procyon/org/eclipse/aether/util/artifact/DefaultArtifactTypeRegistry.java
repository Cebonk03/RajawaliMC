// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.artifact;

import org.eclipse.aether.artifact.ArtifactType;

public final class DefaultArtifactTypeRegistry extends SimpleArtifactTypeRegistry
{
    @Override
    public DefaultArtifactTypeRegistry add(final ArtifactType type) {
        super.add(type);
        return this;
    }
}
