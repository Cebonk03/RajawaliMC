/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.artifact;

import java.io.File;
import java.util.Map;

public interface Artifact {
    public String getGroupId();

    public String getArtifactId();

    public String getVersion();

    public Artifact setVersion(String var1);

    public String getBaseVersion();

    public boolean isSnapshot();

    public String getClassifier();

    public String getExtension();

    public File getFile();

    public Artifact setFile(File var1);

    public String getProperty(String var1, String var2);

    public Map<String, String> getProperties();

    public Artifact setProperties(Map<String, String> var1);
}

