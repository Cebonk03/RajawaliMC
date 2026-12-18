// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.artifact;

import java.util.HashMap;
import org.eclipse.aether.artifact.ArtifactType;
import java.util.Map;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;

class SimpleArtifactTypeRegistry implements ArtifactTypeRegistry
{
    private final Map<String, ArtifactType> types;
    
    SimpleArtifactTypeRegistry() {
        this.types = new HashMap<String, ArtifactType>();
    }
    
    public SimpleArtifactTypeRegistry add(final ArtifactType type) {
        this.types.put(type.getId(), type);
        return this;
    }
    
    @Override
    public ArtifactType get(final String typeId) {
        return this.types.get(typeId);
    }
    
    @Override
    public String toString() {
        return this.types.toString();
    }
}
