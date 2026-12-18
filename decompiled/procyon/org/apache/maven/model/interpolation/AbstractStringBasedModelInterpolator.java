// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.interpolation;

import java.util.HashSet;
import java.util.Arrays;
import org.codehaus.plexus.interpolation.PrefixAwareRecursionInterceptor;
import org.codehaus.plexus.interpolation.RecursionInterceptor;
import org.codehaus.plexus.interpolation.InterpolationPostProcessor;
import java.util.Properties;
import java.util.Map;
import org.codehaus.plexus.interpolation.MapBasedValueSource;
import org.codehaus.plexus.interpolation.PrefixedValueSourceWrapper;
import java.util.ArrayList;
import org.codehaus.plexus.interpolation.ObjectBasedValueSource;
import org.codehaus.plexus.interpolation.PrefixedObjectValueSource;
import org.codehaus.plexus.interpolation.ValueSource;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import java.io.File;
import org.apache.maven.model.Model;
import org.apache.maven.model.path.UrlNormalizer;
import javax.inject.Inject;
import org.apache.maven.model.path.PathTranslator;
import java.util.Collection;
import java.util.List;

public abstract class AbstractStringBasedModelInterpolator implements ModelInterpolator
{
    private static final List<String> PROJECT_PREFIXES;
    private static final Collection<String> TRANSLATED_PATH_EXPRESSIONS;
    @Inject
    private PathTranslator pathTranslator;
    @Inject
    private UrlNormalizer urlNormalizer;
    @Inject
    private ModelVersionProcessor versionProcessor;
    
    public AbstractStringBasedModelInterpolator setPathTranslator(final PathTranslator pathTranslator) {
        this.pathTranslator = pathTranslator;
        return this;
    }
    
    public AbstractStringBasedModelInterpolator setUrlNormalizer(final UrlNormalizer urlNormalizer) {
        this.urlNormalizer = urlNormalizer;
        return this;
    }
    
    public AbstractStringBasedModelInterpolator setVersionPropertiesProcessor(final ModelVersionProcessor processor) {
        this.versionProcessor = processor;
        return this;
    }
    
    protected List<ValueSource> createValueSources(final Model model, final File projectDir, final ModelBuildingRequest config, final ModelProblemCollector problems) {
        final Properties modelProperties = model.getProperties();
        ValueSource modelValueSource1 = (ValueSource)new PrefixedObjectValueSource((List)AbstractStringBasedModelInterpolator.PROJECT_PREFIXES, (Object)model, false);
        if (config.getValidationLevel() >= 20) {
            modelValueSource1 = (ValueSource)new ProblemDetectingValueSource(modelValueSource1, "pom.", "project.", problems);
        }
        ValueSource modelValueSource2 = (ValueSource)new ObjectBasedValueSource((Object)model);
        if (config.getValidationLevel() >= 20) {
            modelValueSource2 = (ValueSource)new ProblemDetectingValueSource(modelValueSource2, "", "project.", problems);
        }
        final List<ValueSource> valueSources = new ArrayList<ValueSource>(9);
        if (projectDir != null) {
            final ValueSource basedirValueSource = (ValueSource)new PrefixedValueSourceWrapper((ValueSource)new AbstractStringBasedModelInterpolator.AbstractStringBasedModelInterpolator$1(this, false, projectDir), (List)AbstractStringBasedModelInterpolator.PROJECT_PREFIXES, true);
            valueSources.add(basedirValueSource);
            final ValueSource baseUriValueSource = (ValueSource)new PrefixedValueSourceWrapper((ValueSource)new AbstractStringBasedModelInterpolator.AbstractStringBasedModelInterpolator$2(this, false, projectDir), (List)AbstractStringBasedModelInterpolator.PROJECT_PREFIXES, false);
            valueSources.add(baseUriValueSource);
            valueSources.add((ValueSource)new BuildTimestampValueSource(config.getBuildStartTime(), modelProperties));
        }
        valueSources.add(modelValueSource1);
        valueSources.add((ValueSource)new MapBasedValueSource((Map)config.getUserProperties()));
        this.versionProcessor.overwriteModelProperties(modelProperties, config);
        valueSources.add((ValueSource)new MapBasedValueSource((Map)modelProperties));
        valueSources.add((ValueSource)new MapBasedValueSource((Map)config.getSystemProperties()));
        valueSources.add((ValueSource)new AbstractStringBasedModelInterpolator.AbstractStringBasedModelInterpolator$3(this, false, config));
        valueSources.add(modelValueSource2);
        return valueSources;
    }
    
    protected List<? extends InterpolationPostProcessor> createPostProcessors(final Model model, final File projectDir, final ModelBuildingRequest config) {
        final List<InterpolationPostProcessor> processors = new ArrayList<InterpolationPostProcessor>(2);
        if (projectDir != null) {
            processors.add((InterpolationPostProcessor)new PathTranslatingPostProcessor((List)AbstractStringBasedModelInterpolator.PROJECT_PREFIXES, (Collection)AbstractStringBasedModelInterpolator.TRANSLATED_PATH_EXPRESSIONS, projectDir, this.pathTranslator));
        }
        processors.add((InterpolationPostProcessor)new UrlNormalizingPostProcessor(this.urlNormalizer));
        return processors;
    }
    
    protected RecursionInterceptor createRecursionInterceptor() {
        return (RecursionInterceptor)new PrefixAwareRecursionInterceptor((Collection)AbstractStringBasedModelInterpolator.PROJECT_PREFIXES);
    }
    
    static {
        PROJECT_PREFIXES = Arrays.asList("pom.", "project.");
        final Collection<String> translatedPrefixes = new HashSet<String>();
        translatedPrefixes.add("build.directory");
        translatedPrefixes.add("build.outputDirectory");
        translatedPrefixes.add("build.testOutputDirectory");
        translatedPrefixes.add("build.sourceDirectory");
        translatedPrefixes.add("build.testSourceDirectory");
        translatedPrefixes.add("build.scriptSourceDirectory");
        translatedPrefixes.add("reporting.outputDirectory");
        TRANSLATED_PATH_EXPRESSIONS = translatedPrefixes;
    }
}
