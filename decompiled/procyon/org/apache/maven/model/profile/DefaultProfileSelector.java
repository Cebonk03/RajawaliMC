// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile;

import org.apache.maven.model.Activation;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem;
import java.util.Iterator;
import java.util.HashSet;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.Profile;
import java.util.Collection;
import java.util.ArrayList;
import javax.inject.Inject;
import org.apache.maven.model.profile.activation.ProfileActivator;
import java.util.List;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultProfileSelector implements ProfileSelector
{
    @Inject
    private List<ProfileActivator> activators;
    
    public DefaultProfileSelector() {
        this.activators = new ArrayList<ProfileActivator>();
    }
    
    public DefaultProfileSelector addProfileActivator(final ProfileActivator profileActivator) {
        if (profileActivator != null) {
            this.activators.add(profileActivator);
        }
        return this;
    }
    
    @Override
    public List<Profile> getActiveProfiles(final Collection<Profile> profiles, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Collection<String> activatedIds = new HashSet<String>(context.getActiveProfileIds());
        final Collection<String> deactivatedIds = new HashSet<String>(context.getInactiveProfileIds());
        final List<Profile> activeProfiles = new ArrayList<Profile>(profiles.size());
        final List<Profile> activePomProfilesByDefault = new ArrayList<Profile>();
        boolean activatedPomProfileNotByDefault = false;
        for (final Profile profile : profiles) {
            if (!deactivatedIds.contains(profile.getId())) {
                if (activatedIds.contains(profile.getId()) || this.isActive(profile, context, problems)) {
                    activeProfiles.add(profile);
                    if (!"pom".equals(profile.getSource())) {
                        continue;
                    }
                    activatedPomProfileNotByDefault = true;
                }
                else {
                    if (!this.isActiveByDefault(profile)) {
                        continue;
                    }
                    if ("pom".equals(profile.getSource())) {
                        activePomProfilesByDefault.add(profile);
                    }
                    else {
                        activeProfiles.add(profile);
                    }
                }
            }
        }
        if (!activatedPomProfileNotByDefault) {
            activeProfiles.addAll(activePomProfilesByDefault);
        }
        return activeProfiles;
    }
    
    private boolean isActive(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        boolean isActive = false;
        for (final ProfileActivator activator : this.activators) {
            if (activator.presentInConfig(profile, context, problems)) {
                isActive = true;
            }
        }
        for (final ProfileActivator activator : this.activators) {
            try {
                if (!activator.presentInConfig(profile, context, problems)) {
                    continue;
                }
                isActive &= activator.isActive(profile, context, problems);
            }
            catch (final RuntimeException e) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Failed to determine activation for profile " + profile.getId()).setLocation(profile.getLocation("")).setException((Exception)e));
                return false;
            }
        }
        return isActive;
    }
    
    private boolean isActiveByDefault(final Profile profile) {
        final Activation activation = profile.getActivation();
        return activation != null && activation.isActiveByDefault();
    }
}
