// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile.activation;

import org.apache.maven.model.ActivationFile;
import org.apache.maven.model.Activation;
import java.io.File;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem;
import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.profile.ProfileActivationContext;
import org.apache.maven.model.Profile;
import javax.inject.Inject;
import org.apache.maven.model.path.ProfileActivationFilePathInterpolator;
import javax.inject.Singleton;
import javax.inject.Named;

@Named("file")
@Singleton
public class FileProfileActivator implements ProfileActivator
{
    @Inject
    private ProfileActivationFilePathInterpolator profileActivationFilePathInterpolator;
    
    public FileProfileActivator setProfileActivationFilePathInterpolator(final ProfileActivationFilePathInterpolator profileActivationFilePathInterpolator) {
        this.profileActivationFilePathInterpolator = profileActivationFilePathInterpolator;
        return this;
    }
    
    @Override
    public boolean isActive(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final ActivationFile file = activation.getFile();
        if (file == null) {
            return false;
        }
        String path;
        boolean missing;
        if (StringUtils.isNotEmpty(file.getExists())) {
            path = file.getExists();
            missing = false;
        }
        else {
            if (!StringUtils.isNotEmpty(file.getMissing())) {
                return false;
            }
            path = file.getMissing();
            missing = true;
        }
        try {
            path = this.profileActivationFilePathInterpolator.interpolate(path, context);
        }
        catch (final InterpolationException e) {
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Failed to interpolate file location " + path + " for profile " + profile.getId() + ": " + e.getMessage()).setLocation(file.getLocation((Object)(missing ? "missing" : "exists"))).setException((Exception)e));
            return false;
        }
        if (path == null) {
            return false;
        }
        final File f = new File(path);
        if (!f.isAbsolute()) {
            return false;
        }
        final boolean fileExists = f.exists();
        return missing ? (!fileExists) : fileExists;
    }
    
    @Override
    public boolean presentInConfig(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final ActivationFile file = activation.getFile();
        return file != null;
    }
}
