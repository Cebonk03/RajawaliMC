// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.Model;
import org.apache.maven.model.plugin.DefaultReportingConverter;
import org.apache.maven.model.plugin.ReportingConverter;
import org.apache.maven.model.plugin.DefaultReportConfigurationExpander;
import org.apache.maven.model.plugin.ReportConfigurationExpander;
import org.apache.maven.model.plugin.DefaultPluginConfigurationExpander;
import org.apache.maven.model.plugin.PluginConfigurationExpander;
import org.apache.maven.model.management.DefaultPluginManagementInjector;
import org.apache.maven.model.management.PluginManagementInjector;
import org.apache.maven.model.plugin.LifecycleBindingsInjector;
import org.apache.maven.model.management.DefaultDependencyManagementInjector;
import org.apache.maven.model.management.DependencyManagementInjector;
import org.apache.maven.model.composition.DefaultDependencyManagementImporter;
import org.apache.maven.model.composition.DependencyManagementImporter;
import org.apache.maven.model.superpom.DefaultSuperPomProvider;
import org.apache.maven.model.superpom.SuperPomProvider;
import org.apache.maven.model.profile.DefaultProfileInjector;
import org.apache.maven.model.profile.ProfileInjector;
import org.apache.maven.model.inheritance.DefaultInheritanceAssembler;
import org.apache.maven.model.inheritance.InheritanceAssembler;
import org.apache.maven.model.path.DefaultModelUrlNormalizer;
import org.apache.maven.model.path.ModelUrlNormalizer;
import org.apache.maven.model.path.DefaultModelPathTranslator;
import org.apache.maven.model.path.ModelPathTranslator;
import org.apache.maven.model.normalization.DefaultModelNormalizer;
import org.apache.maven.model.normalization.ModelNormalizer;
import org.apache.maven.model.validation.DefaultModelValidator;
import org.apache.maven.model.validation.ModelValidator;
import org.apache.maven.model.interpolation.DefaultModelVersionProcessor;
import org.apache.maven.model.interpolation.ModelVersionProcessor;
import org.apache.maven.model.interpolation.StringVisitorModelInterpolator;
import org.apache.maven.model.interpolation.ModelInterpolator;
import org.apache.maven.model.path.DefaultPathTranslator;
import org.apache.maven.model.path.PathTranslator;
import org.apache.maven.model.path.DefaultUrlNormalizer;
import org.apache.maven.model.path.UrlNormalizer;
import org.apache.maven.model.path.ProfileActivationFilePathInterpolator;
import org.apache.maven.model.profile.activation.FileProfileActivator;
import org.apache.maven.model.profile.activation.PropertyProfileActivator;
import org.apache.maven.model.profile.activation.OperatingSystemProfileActivator;
import org.apache.maven.model.profile.activation.JdkVersionProfileActivator;
import org.apache.maven.model.profile.activation.ProfileActivator;
import org.apache.maven.model.profile.DefaultProfileSelector;
import org.apache.maven.model.profile.ProfileSelector;
import org.apache.maven.model.io.DefaultModelReader;
import org.apache.maven.model.io.ModelReader;
import org.apache.maven.model.locator.DefaultModelLocator;
import org.apache.maven.model.locator.ModelLocator;

public class DefaultModelBuilderFactory
{
    protected ModelProcessor newModelProcessor() {
        final DefaultModelProcessor processor = new DefaultModelProcessor();
        processor.setModelLocator(this.newModelLocator());
        processor.setModelReader(this.newModelReader());
        return processor;
    }
    
    protected ModelLocator newModelLocator() {
        return new DefaultModelLocator();
    }
    
    protected ModelReader newModelReader() {
        return new DefaultModelReader();
    }
    
    protected ProfileSelector newProfileSelector() {
        final DefaultProfileSelector profileSelector = new DefaultProfileSelector();
        for (final ProfileActivator activator : this.newProfileActivators()) {
            profileSelector.addProfileActivator(activator);
        }
        return profileSelector;
    }
    
    protected ProfileActivator[] newProfileActivators() {
        return new ProfileActivator[] { new JdkVersionProfileActivator(), new OperatingSystemProfileActivator(), new PropertyProfileActivator(), new FileProfileActivator().setProfileActivationFilePathInterpolator(this.newProfileActivationFilePathInterpolator()) };
    }
    
    protected ProfileActivationFilePathInterpolator newProfileActivationFilePathInterpolator() {
        return new ProfileActivationFilePathInterpolator().setPathTranslator(this.newPathTranslator());
    }
    
    protected UrlNormalizer newUrlNormalizer() {
        return new DefaultUrlNormalizer();
    }
    
    protected PathTranslator newPathTranslator() {
        return new DefaultPathTranslator();
    }
    
    protected ModelInterpolator newModelInterpolator() {
        final UrlNormalizer normalizer = this.newUrlNormalizer();
        final PathTranslator pathTranslator = this.newPathTranslator();
        return new StringVisitorModelInterpolator().setPathTranslator(pathTranslator).setUrlNormalizer(normalizer).setVersionPropertiesProcessor(this.newModelVersionPropertiesProcessor());
    }
    
    protected ModelVersionProcessor newModelVersionPropertiesProcessor() {
        return new DefaultModelVersionProcessor();
    }
    
    protected ModelValidator newModelValidator() {
        return new DefaultModelValidator(this.newModelVersionPropertiesProcessor());
    }
    
    protected ModelNormalizer newModelNormalizer() {
        return new DefaultModelNormalizer();
    }
    
    protected ModelPathTranslator newModelPathTranslator() {
        return new DefaultModelPathTranslator().setPathTranslator(this.newPathTranslator());
    }
    
    protected ModelUrlNormalizer newModelUrlNormalizer() {
        return new DefaultModelUrlNormalizer().setUrlNormalizer(this.newUrlNormalizer());
    }
    
    protected InheritanceAssembler newInheritanceAssembler() {
        return new DefaultInheritanceAssembler();
    }
    
    protected ProfileInjector newProfileInjector() {
        return new DefaultProfileInjector();
    }
    
    protected SuperPomProvider newSuperPomProvider() {
        return new DefaultSuperPomProvider().setModelProcessor(this.newModelProcessor());
    }
    
    protected DependencyManagementImporter newDependencyManagementImporter() {
        return new DefaultDependencyManagementImporter();
    }
    
    protected DependencyManagementInjector newDependencyManagementInjector() {
        return new DefaultDependencyManagementInjector();
    }
    
    protected LifecycleBindingsInjector newLifecycleBindingsInjector() {
        return new StubLifecycleBindingsInjector(null);
    }
    
    protected PluginManagementInjector newPluginManagementInjector() {
        return new DefaultPluginManagementInjector();
    }
    
    protected PluginConfigurationExpander newPluginConfigurationExpander() {
        return new DefaultPluginConfigurationExpander();
    }
    
    protected ReportConfigurationExpander newReportConfigurationExpander() {
        return new DefaultReportConfigurationExpander();
    }
    
    protected ReportingConverter newReportingConverter() {
        return new DefaultReportingConverter();
    }
    
    public DefaultModelBuilder newInstance() {
        final DefaultModelBuilder modelBuilder = new DefaultModelBuilder();
        modelBuilder.setModelProcessor(this.newModelProcessor());
        modelBuilder.setModelValidator(this.newModelValidator());
        modelBuilder.setModelNormalizer(this.newModelNormalizer());
        modelBuilder.setModelPathTranslator(this.newModelPathTranslator());
        modelBuilder.setModelUrlNormalizer(this.newModelUrlNormalizer());
        modelBuilder.setModelInterpolator(this.newModelInterpolator());
        modelBuilder.setInheritanceAssembler(this.newInheritanceAssembler());
        modelBuilder.setProfileInjector(this.newProfileInjector());
        modelBuilder.setProfileSelector(this.newProfileSelector());
        modelBuilder.setSuperPomProvider(this.newSuperPomProvider());
        modelBuilder.setDependencyManagementImporter(this.newDependencyManagementImporter());
        modelBuilder.setDependencyManagementInjector(this.newDependencyManagementInjector());
        modelBuilder.setLifecycleBindingsInjector(this.newLifecycleBindingsInjector());
        modelBuilder.setPluginManagementInjector(this.newPluginManagementInjector());
        modelBuilder.setPluginConfigurationExpander(this.newPluginConfigurationExpander());
        modelBuilder.setReportConfigurationExpander(this.newReportConfigurationExpander());
        modelBuilder.setReportingConverter(this.newReportingConverter());
        modelBuilder.setProfileActivationFilePathInterpolator(this.newProfileActivationFilePathInterpolator());
        return modelBuilder;
    }
    
    private static class StubLifecycleBindingsInjector implements LifecycleBindingsInjector
    {
        @Override
        public void injectLifecycleBindings(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        }
    }
}
