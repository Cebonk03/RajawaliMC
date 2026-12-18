// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile.activation;

import org.apache.maven.model.ActivationProperty;
import org.apache.maven.model.Activation;
import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.profile.ProfileActivationContext;
import org.apache.maven.model.Profile;
import javax.inject.Singleton;
import javax.inject.Named;

@Named("property")
@Singleton
public class PropertyProfileActivator implements ProfileActivator
{
    @Override
    public boolean isActive(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final ActivationProperty property = activation.getProperty();
        if (property == null) {
            return false;
        }
        String name = property.getName();
        boolean reverseName = false;
        if (name != null && name.startsWith("!")) {
            reverseName = true;
            name = name.substring(1);
        }
        if (name == null || name.length() <= 0) {
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("The property name is required to activate the profile " + profile.getId()).setLocation(property.getLocation((Object)"")));
            return false;
        }
        String sysValue = context.getUserProperties().get(name);
        if (sysValue == null) {
            sysValue = context.getSystemProperties().get(name);
        }
        String propValue = property.getValue();
        if (StringUtils.isNotEmpty(propValue)) {
            boolean reverseValue = false;
            if (propValue.startsWith("!")) {
                reverseValue = true;
                propValue = propValue.substring(1);
            }
            final boolean result = propValue.equals(sysValue);
            return reverseValue ? (!result) : result;
        }
        final boolean result2 = StringUtils.isNotEmpty(sysValue);
        return reverseName ? (!result2) : result2;
    }
    
    @Override
    public boolean presentInConfig(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final ActivationProperty property = activation.getProperty();
        return property != null;
    }
}
