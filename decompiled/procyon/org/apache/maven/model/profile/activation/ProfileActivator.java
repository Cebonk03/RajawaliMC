// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile.activation;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.profile.ProfileActivationContext;
import org.apache.maven.model.Profile;

public interface ProfileActivator
{
    boolean isActive(final Profile p0, final ProfileActivationContext p1, final ModelProblemCollector p2);
    
    boolean presentInConfig(final Profile p0, final ProfileActivationContext p1, final ModelProblemCollector p2);
}
