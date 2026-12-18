// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.metadata;

import java.util.Map;
import java.io.File;

public interface Metadata
{
    String getGroupId();
    
    String getArtifactId();
    
    String getVersion();
    
    String getType();
    
    Metadata.Nature getNature();
    
    File getFile();
    
    Metadata setFile(final File p0);
    
    String getProperty(final String p0, final String p1);
    
    Map<String, String> getProperties();
    
    Metadata setProperties(final Map<String, String> p0);
}
