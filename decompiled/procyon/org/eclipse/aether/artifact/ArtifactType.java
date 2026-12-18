// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.artifact;

import java.util.Map;

public interface ArtifactType
{
    String getId();
    
    String getExtension();
    
    String getClassifier();
    
    Map<String, String> getProperties();
}
