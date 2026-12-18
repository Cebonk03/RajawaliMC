// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.interpolation;

import org.codehaus.plexus.interpolation.RecursionInterceptor;
import java.util.Iterator;
import java.util.Map;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import java.util.HashMap;
import org.codehaus.plexus.interpolation.InterpolationPostProcessor;
import org.codehaus.plexus.interpolation.ValueSource;
import java.util.List;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import java.io.File;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class StringVisitorModelInterpolator extends AbstractStringBasedModelInterpolator
{
    @Override
    public Model interpolateModel(final Model model, final File projectDir, final ModelBuildingRequest config, final ModelProblemCollector problems) {
        final List<? extends ValueSource> valueSources = this.createValueSources(model, projectDir, config, problems);
        final List<? extends InterpolationPostProcessor> postProcessors = this.createPostProcessors(model, projectDir, config);
        final InnerInterpolator innerInterpolator = this.createInterpolator(valueSources, postProcessors, problems);
        new StringVisitorModelInterpolator.ModelVisitor(innerInterpolator).visit(model);
        return model;
    }
    
    private InnerInterpolator createInterpolator(final List<? extends ValueSource> valueSources, final List<? extends InterpolationPostProcessor> postProcessors, final ModelProblemCollector problems) {
        final Map<String, String> cache = new HashMap<String, String>();
        final StringSearchInterpolator interpolator = new StringSearchInterpolator();
        interpolator.setCacheAnswers(true);
        for (final ValueSource vs : valueSources) {
            interpolator.addValueSource(vs);
        }
        for (final InterpolationPostProcessor postProcessor : postProcessors) {
            interpolator.addPostProcessor(postProcessor);
        }
        final RecursionInterceptor recursionInterceptor = this.createRecursionInterceptor();
        return (InnerInterpolator)new StringVisitorModelInterpolator.StringVisitorModelInterpolator$1(this, (Map)cache, interpolator, recursionInterceptor, problems);
    }
    
    interface InnerInterpolator
    {
        String interpolate(final String p0);
    }
}
