// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Model;

public interface ProfileInjector
{
    void injectProfile(final Model p0, final Profile p1, final ModelBuildingRequest p2, final ModelProblemCollector p3);
}
