// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile;

import java.util.List;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.Profile;
import java.util.Collection;

public interface ProfileSelector
{
    List<Profile> getActiveProfiles(final Collection<Profile> p0, final ProfileActivationContext p1, final ModelProblemCollector p2);
}
