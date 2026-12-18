// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.interpolation;

import org.apache.maven.model.building.ModelBuildingRequest;
import java.util.Properties;

public interface ModelVersionProcessor
{
    boolean isValidProperty(final String p0);
    
    void overwriteModelProperties(final Properties p0, final ModelBuildingRequest p1);
}
