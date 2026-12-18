/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.util.artifact;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.aether.artifact.ArtifactType;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;

class SimpleArtifactTypeRegistry
implements ArtifactTypeRegistry {
    private final Map<String, ArtifactType> types = new HashMap<String, ArtifactType>();
    private static transient /* synthetic */ String NQHpLotLQT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    SimpleArtifactTypeRegistry() {
    }

    public SimpleArtifactTypeRegistry add(ArtifactType type) {
        this.types.put(type.getId(), type);
        return this;
    }

    @Override
    public ArtifactType get(String typeId) {
        return this.types.get(typeId);
    }

    public String toString() {
        return this.types.toString();
    }
}

