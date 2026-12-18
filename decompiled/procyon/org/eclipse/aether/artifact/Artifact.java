// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.artifact;

import java.util.Map;
import java.io.File;

public interface Artifact
{
    String getGroupId();
    
    String getArtifactId();
    
    String getVersion();
    
    Artifact setVersion(final String p0);
    
    String getBaseVersion();
    
    boolean isSnapshot();
    
    String getClassifier();
    
    String getExtension();
    
    File getFile();
    
    Artifact setFile(final File p0);
    
    String getProperty(final String p0, final String p1);
    
    Map<String, String> getProperties();
    
    Artifact setProperties(final Map<String, String> p0);
}
