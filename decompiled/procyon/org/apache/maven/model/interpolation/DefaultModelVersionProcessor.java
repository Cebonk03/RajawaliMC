// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.interpolation;

import org.apache.maven.model.building.ModelBuildingRequest;
import java.util.Properties;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelVersionProcessor implements ModelVersionProcessor
{
    private static final String SHA1_PROPERTY = "sha1";
    private static final String CHANGELIST_PROPERTY = "changelist";
    private static final String REVISION_PROPERTY = "revision";
    
    @Override
    public boolean isValidProperty(final String property) {
        return "revision".equals(property) || "changelist".equals(property) || "sha1".equals(property);
    }
    
    @Override
    public void overwriteModelProperties(final Properties modelProperties, final ModelBuildingRequest request) {
        if (request.getUserProperties().containsKey("revision")) {
            modelProperties.put("revision", request.getUserProperties().get("revision"));
        }
        if (request.getUserProperties().containsKey("changelist")) {
            modelProperties.put("changelist", request.getUserProperties().get("changelist"));
        }
        if (request.getUserProperties().containsKey("sha1")) {
            modelProperties.put("sha1", request.getUserProperties().get("sha1"));
        }
    }
}
