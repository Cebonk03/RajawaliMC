// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.validation;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;

public interface ModelValidator
{
    void validateRawModel(final Model p0, final ModelBuildingRequest p1, final ModelProblemCollector p2);
    
    void validateEffectiveModel(final Model p0, final ModelBuildingRequest p1, final ModelProblemCollector p2);
}
