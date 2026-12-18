// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.artifact.versioning;

public interface ArtifactVersion extends Comparable<ArtifactVersion>
{
    int getMajorVersion();
    
    int getMinorVersion();
    
    int getIncrementalVersion();
    
    int getBuildNumber();
    
    String getQualifier();
    
    void parseVersion(final String p0);
}
