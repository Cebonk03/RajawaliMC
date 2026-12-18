/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.artifact;

import java.util.Map;

public interface ArtifactType {
    public String getId();

    public String getExtension();

    public String getClassifier();

    public Map<String, String> getProperties();
}

