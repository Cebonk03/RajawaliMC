// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import org.codehaus.plexus.interpolation.InterpolationException;
import java.io.File;
import java.util.Map;
import org.codehaus.plexus.interpolation.MapBasedValueSource;
import org.codehaus.plexus.interpolation.ValueSource;
import org.codehaus.plexus.interpolation.RegexBasedInterpolator;
import org.apache.maven.model.profile.ProfileActivationContext;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class ProfileActivationFilePathInterpolator
{
    @Inject
    private PathTranslator pathTranslator;
    
    public ProfileActivationFilePathInterpolator setPathTranslator(final PathTranslator pathTranslator) {
        this.pathTranslator = pathTranslator;
        return this;
    }
    
    public String interpolate(final String path, final ProfileActivationContext context) throws InterpolationException {
        if (path == null) {
            return null;
        }
        final RegexBasedInterpolator interpolator = new RegexBasedInterpolator();
        final File basedir = context.getProjectDirectory();
        if (basedir != null) {
            interpolator.addValueSource((ValueSource)new ProfileActivationFilePathInterpolator.ProfileActivationFilePathInterpolator$1(this, false, basedir));
        }
        else if (path.contains("${basedir}")) {
            return null;
        }
        interpolator.addValueSource((ValueSource)new MapBasedValueSource((Map)context.getProjectProperties()));
        interpolator.addValueSource((ValueSource)new MapBasedValueSource((Map)context.getUserProperties()));
        interpolator.addValueSource((ValueSource)new MapBasedValueSource((Map)context.getSystemProperties()));
        final String absolutePath = interpolator.interpolate(path, "");
        return this.pathTranslator.alignToBaseDirectory(absolutePath, basedir);
    }
}
