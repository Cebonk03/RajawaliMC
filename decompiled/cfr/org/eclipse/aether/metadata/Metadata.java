/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.metadata;

import java.io.File;
import java.util.Map;

public interface Metadata {
    public String getGroupId();

    public String getArtifactId();

    public String getVersion();

    public String getType();

    public Nature getNature();

    public File getFile();

    public Metadata setFile(File var1);

    public String getProperty(String var1, String var2);

    public Map<String, String> getProperties();

    public Metadata setProperties(Map<String, String> var1);

    public static enum Nature {
        RELEASE,
        SNAPSHOT,
        RELEASE_OR_SNAPSHOT;

    }
}

