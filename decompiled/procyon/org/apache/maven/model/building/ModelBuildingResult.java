// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.Profile;
import org.apache.maven.model.Model;
import java.util.List;

public interface ModelBuildingResult
{
    List<String> getModelIds();
    
    Model getEffectiveModel();
    
    Model getRawModel();
    
    Model getRawModel(final String p0);
    
    List<Profile> getActivePomProfiles(final String p0);
    
    List<Profile> getActiveExternalProfiles();
    
    List<ModelProblem> getProblems();
}
