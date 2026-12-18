// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Dependency;
import java.util.Objects;
import org.apache.maven.model.resolution.WorkspaceModelResolver;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.apache.maven.model.resolution.UnresolvableModelException;
import org.apache.maven.model.Parent;
import org.codehaus.plexus.interpolation.ValueSource;
import org.codehaus.plexus.interpolation.MapBasedValueSource;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import org.apache.maven.model.InputLocation;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Build;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.resolution.InvalidRepositoryException;
import org.apache.maven.model.Repository;
import org.apache.maven.model.resolution.ModelResolver;
import java.io.IOException;
import org.apache.maven.model.io.ModelParseException;
import java.util.HashMap;
import org.apache.maven.model.InputSource;
import java.io.File;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.ActivationFile;
import org.apache.maven.model.Activation;
import java.util.Iterator;
import org.apache.maven.model.profile.DefaultProfileActivationContext;
import org.apache.maven.model.Model;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.List;
import org.apache.maven.model.profile.ProfileActivationContext;
import org.apache.maven.model.Profile;
import java.util.Collection;
import java.util.LinkedHashSet;
import org.apache.maven.model.path.ProfileActivationFilePathInterpolator;
import org.apache.maven.model.plugin.ReportingConverter;
import org.apache.maven.model.plugin.ReportConfigurationExpander;
import org.apache.maven.model.plugin.PluginConfigurationExpander;
import org.eclipse.sisu.Nullable;
import org.apache.maven.model.plugin.LifecycleBindingsInjector;
import org.apache.maven.model.composition.DependencyManagementImporter;
import org.apache.maven.model.management.DependencyManagementInjector;
import org.apache.maven.model.management.PluginManagementInjector;
import org.apache.maven.model.profile.ProfileInjector;
import org.apache.maven.model.profile.ProfileSelector;
import org.apache.maven.model.inheritance.InheritanceAssembler;
import org.apache.maven.model.superpom.SuperPomProvider;
import org.apache.maven.model.path.ModelUrlNormalizer;
import org.apache.maven.model.path.ModelPathTranslator;
import org.apache.maven.model.interpolation.ModelInterpolator;
import org.apache.maven.model.normalization.ModelNormalizer;
import org.apache.maven.model.validation.ModelValidator;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelBuilder implements ModelBuilder
{
    @Inject
    private ModelProcessor modelProcessor;
    @Inject
    private ModelValidator modelValidator;
    @Inject
    private ModelNormalizer modelNormalizer;
    @Inject
    private ModelInterpolator modelInterpolator;
    @Inject
    private ModelPathTranslator modelPathTranslator;
    @Inject
    private ModelUrlNormalizer modelUrlNormalizer;
    @Inject
    private SuperPomProvider superPomProvider;
    @Inject
    private InheritanceAssembler inheritanceAssembler;
    @Inject
    private ProfileSelector profileSelector;
    @Inject
    private ProfileInjector profileInjector;
    @Inject
    private PluginManagementInjector pluginManagementInjector;
    @Inject
    private DependencyManagementInjector dependencyManagementInjector;
    @Inject
    private DependencyManagementImporter dependencyManagementImporter;
    @Inject
    @Nullable
    private LifecycleBindingsInjector lifecycleBindingsInjector;
    @Inject
    private PluginConfigurationExpander pluginConfigurationExpander;
    @Inject
    private ReportConfigurationExpander reportConfigurationExpander;
    @Inject
    private ReportingConverter reportingConverter;
    @Inject
    private ProfileActivationFilePathInterpolator profileActivationFilePathInterpolator;
    
    public DefaultModelBuilder setModelProcessor(final ModelProcessor modelProcessor) {
        this.modelProcessor = modelProcessor;
        return this;
    }
    
    public DefaultModelBuilder setModelValidator(final ModelValidator modelValidator) {
        this.modelValidator = modelValidator;
        return this;
    }
    
    public DefaultModelBuilder setModelNormalizer(final ModelNormalizer modelNormalizer) {
        this.modelNormalizer = modelNormalizer;
        return this;
    }
    
    public DefaultModelBuilder setModelInterpolator(final ModelInterpolator modelInterpolator) {
        this.modelInterpolator = modelInterpolator;
        return this;
    }
    
    public DefaultModelBuilder setModelPathTranslator(final ModelPathTranslator modelPathTranslator) {
        this.modelPathTranslator = modelPathTranslator;
        return this;
    }
    
    public DefaultModelBuilder setModelUrlNormalizer(final ModelUrlNormalizer modelUrlNormalizer) {
        this.modelUrlNormalizer = modelUrlNormalizer;
        return this;
    }
    
    public DefaultModelBuilder setSuperPomProvider(final SuperPomProvider superPomProvider) {
        this.superPomProvider = superPomProvider;
        return this;
    }
    
    public DefaultModelBuilder setProfileSelector(final ProfileSelector profileSelector) {
        this.profileSelector = profileSelector;
        return this;
    }
    
    public DefaultModelBuilder setProfileInjector(final ProfileInjector profileInjector) {
        this.profileInjector = profileInjector;
        return this;
    }
    
    public DefaultModelBuilder setInheritanceAssembler(final InheritanceAssembler inheritanceAssembler) {
        this.inheritanceAssembler = inheritanceAssembler;
        return this;
    }
    
    public DefaultModelBuilder setDependencyManagementImporter(final DependencyManagementImporter depMgmtImporter) {
        this.dependencyManagementImporter = depMgmtImporter;
        return this;
    }
    
    public DefaultModelBuilder setDependencyManagementInjector(final DependencyManagementInjector depMgmtInjector) {
        this.dependencyManagementInjector = depMgmtInjector;
        return this;
    }
    
    public DefaultModelBuilder setLifecycleBindingsInjector(final LifecycleBindingsInjector lifecycleBindingsInjector) {
        this.lifecycleBindingsInjector = lifecycleBindingsInjector;
        return this;
    }
    
    public DefaultModelBuilder setPluginConfigurationExpander(final PluginConfigurationExpander pluginConfigurationExpander) {
        this.pluginConfigurationExpander = pluginConfigurationExpander;
        return this;
    }
    
    public DefaultModelBuilder setPluginManagementInjector(final PluginManagementInjector pluginManagementInjector) {
        this.pluginManagementInjector = pluginManagementInjector;
        return this;
    }
    
    public DefaultModelBuilder setReportConfigurationExpander(final ReportConfigurationExpander reportConfigurationExpander) {
        this.reportConfigurationExpander = reportConfigurationExpander;
        return this;
    }
    
    public DefaultModelBuilder setReportingConverter(final ReportingConverter reportingConverter) {
        this.reportingConverter = reportingConverter;
        return this;
    }
    
    public DefaultModelBuilder setProfileActivationFilePathInterpolator(final ProfileActivationFilePathInterpolator profileActivationFilePathInterpolator) {
        this.profileActivationFilePathInterpolator = profileActivationFilePathInterpolator;
        return this;
    }
    
    @Override
    public ModelBuildingResult build(final ModelBuildingRequest request) throws ModelBuildingException {
        return this.build(request, new LinkedHashSet<String>());
    }
    
    protected ModelBuildingResult build(final ModelBuildingRequest request, final Collection<String> importIds) throws ModelBuildingException {
        final DefaultModelBuildingResult result = new DefaultModelBuildingResult();
        final DefaultModelProblemCollector problems = new DefaultModelProblemCollector((ModelBuildingResult)result);
        Model inputModel = request.getRawModel();
        if (inputModel == null) {
            inputModel = this.readModel(request.getModelSource(), request.getPomFile(), request, problems);
        }
        final DefaultProfileActivationContext profileActivationContext = this.getProfileActivationContext(request, inputModel);
        problems.setSource("(external profiles)");
        final List<Profile> activeExternalProfiles = this.profileSelector.getActiveProfiles(request.getProfiles(), (ProfileActivationContext)profileActivationContext, (ModelProblemCollector)problems);
        result.setActiveExternalProfiles((List)activeExternalProfiles);
        if (!activeExternalProfiles.isEmpty()) {
            final Properties profileProps = new Properties();
            for (final Profile profile : activeExternalProfiles) {
                profileProps.putAll(profile.getProperties());
            }
            profileProps.putAll(profileActivationContext.getUserProperties());
            profileActivationContext.setUserProperties(profileProps);
        }
        problems.setRootModel(inputModel);
        final ModelData resultData = new ModelData(request.getModelSource(), inputModel);
        final ModelData superData = new ModelData((ModelSource)null, this.getSuperModel());
        final Collection<String> parentIds = new LinkedHashSet<String>();
        final List<ModelData> lineage = new ArrayList<ModelData>();
        ModelData currentData = resultData;
        while (currentData != null) {
            lineage.add(currentData);
            final Model rawModel = currentData.getModel();
            currentData.setRawModel(rawModel);
            final Model tmpModel = rawModel.clone();
            currentData.setModel(tmpModel);
            problems.setSource(tmpModel);
            this.modelNormalizer.mergeDuplicates(tmpModel, request, (ModelProblemCollector)problems);
            profileActivationContext.setProjectProperties(tmpModel.getProperties());
            final List<Profile> activePomProfiles = this.profileSelector.getActiveProfiles(rawModel.getProfiles(), (ProfileActivationContext)profileActivationContext, (ModelProblemCollector)problems);
            currentData.setActiveProfiles((List)activePomProfiles);
            final Map<String, Activation> interpolatedActivations = this.getInterpolatedActivations(rawModel, profileActivationContext, problems);
            this.injectProfileActivations(tmpModel, interpolatedActivations);
            for (final Profile activeProfile : activePomProfiles) {
                this.profileInjector.injectProfile(tmpModel, activeProfile, request, (ModelProblemCollector)problems);
            }
            if (currentData == resultData) {
                for (final Profile activeProfile : activeExternalProfiles) {
                    this.profileInjector.injectProfile(tmpModel, activeProfile, request, (ModelProblemCollector)problems);
                }
            }
            if (currentData == superData) {
                break;
            }
            this.configureResolver(request.getModelResolver(), tmpModel, problems);
            final ModelData parentData = this.readParent(tmpModel, currentData.getSource(), request, problems);
            if (parentData == null) {
                currentData = superData;
            }
            else if (currentData == resultData) {
                currentData.setGroupId((currentData.getRawModel().getGroupId() == null) ? parentData.getGroupId() : currentData.getRawModel().getGroupId());
                currentData.setVersion((currentData.getRawModel().getVersion() == null) ? parentData.getVersion() : currentData.getRawModel().getVersion());
                currentData.setArtifactId(currentData.getRawModel().getArtifactId());
                parentIds.add(currentData.getId());
                currentData.setGroupId((String)null);
                currentData.setArtifactId((String)null);
                currentData.setVersion((String)null);
                currentData = parentData;
            }
            else {
                if (!parentIds.add(parentData.getId())) {
                    String message = "The parents form a cycle: ";
                    for (final String modelId : parentIds) {
                        message = message + modelId + " -> ";
                    }
                    message += parentData.getId();
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage(message));
                    throw problems.newModelBuildingException();
                }
                currentData = parentData;
            }
        }
        problems.setSource(inputModel);
        this.checkPluginVersions(lineage, request, (ModelProblemCollector)problems);
        this.assembleInheritance(lineage, request, (ModelProblemCollector)problems);
        Model resultModel = resultData.getModel();
        problems.setSource(resultModel);
        problems.setRootModel(resultModel);
        resultModel = this.interpolateModel(resultModel, request, (ModelProblemCollector)problems);
        resultData.setModel(resultModel);
        if (resultModel.getParent() != null) {
            final ModelData parentData2 = lineage.get(1);
            if (parentData2.getVersion() == null || parentData2.getVersion().contains("${")) {
                final Model interpolatedParent = this.interpolateModel(parentData2.getModel(), request, (ModelProblemCollector)problems);
                parentData2.setVersion(interpolatedParent.getVersion());
            }
        }
        this.modelUrlNormalizer.normalize(resultModel, request);
        this.configureResolver(request.getModelResolver(), resultModel, problems, true);
        resultData.setGroupId(resultModel.getGroupId());
        resultData.setArtifactId(resultModel.getArtifactId());
        resultData.setVersion(resultModel.getVersion());
        result.setEffectiveModel(resultModel);
        for (final ModelData currentData2 : lineage) {
            final String modelId2 = (currentData2 != superData) ? currentData2.getId() : "";
            result.addModelId(modelId2);
            result.setActivePomProfiles(modelId2, currentData2.getActiveProfiles());
            result.setRawModel(modelId2, currentData2.getRawModel());
        }
        if (!request.isTwoPhaseBuilding()) {
            this.build(request, (ModelBuildingResult)result, importIds);
        }
        return (ModelBuildingResult)result;
    }
    
    private Map<String, Activation> getInterpolatedActivations(final Model rawModel, final DefaultProfileActivationContext context, final DefaultModelProblemCollector problems) {
        final Map<String, Activation> interpolatedActivations = this.getProfileActivations(rawModel, true);
        for (final Activation activation : interpolatedActivations.values()) {
            if (activation.getFile() != null) {
                this.replaceWithInterpolatedValue(activation.getFile(), (ProfileActivationContext)context, problems);
            }
        }
        return interpolatedActivations;
    }
    
    private void replaceWithInterpolatedValue(final ActivationFile activationFile, final ProfileActivationContext context, final DefaultModelProblemCollector problems) {
        try {
            if (StringUtils.isNotEmpty(activationFile.getExists())) {
                final String path = activationFile.getExists();
                final String absolutePath = this.profileActivationFilePathInterpolator.interpolate(path, context);
                activationFile.setExists(absolutePath);
            }
            else if (StringUtils.isNotEmpty(activationFile.getMissing())) {
                final String path = activationFile.getMissing();
                final String absolutePath = this.profileActivationFilePathInterpolator.interpolate(path, context);
                activationFile.setMissing(absolutePath);
            }
        }
        catch (final InterpolationException e) {
            final String path2 = StringUtils.isNotEmpty(activationFile.getExists()) ? activationFile.getExists() : activationFile.getMissing();
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Failed to interpolate file location " + path2 + ": " + e.getMessage()).setLocation(activationFile.getLocation((Object)(StringUtils.isNotEmpty(activationFile.getExists()) ? "exists" : "missing"))).setException((Exception)e));
        }
    }
    
    @Override
    public ModelBuildingResult build(final ModelBuildingRequest request, final ModelBuildingResult result) throws ModelBuildingException {
        return this.build(request, result, new LinkedHashSet<String>());
    }
    
    private ModelBuildingResult build(final ModelBuildingRequest request, final ModelBuildingResult result, final Collection<String> imports) throws ModelBuildingException {
        final Model resultModel = result.getEffectiveModel();
        final DefaultModelProblemCollector problems = new DefaultModelProblemCollector(result);
        problems.setSource(resultModel);
        problems.setRootModel(resultModel);
        this.modelPathTranslator.alignToBaseDirectory(resultModel, resultModel.getProjectDirectory(), request);
        this.pluginManagementInjector.injectManagement(resultModel, request, (ModelProblemCollector)problems);
        this.fireEvent(resultModel, request, (ModelProblemCollector)problems, ModelBuildingEventCatapult.BUILD_EXTENSIONS_ASSEMBLED);
        if (request.isProcessPlugins()) {
            if (this.lifecycleBindingsInjector == null) {
                throw new IllegalStateException("lifecycle bindings injector is missing");
            }
            this.lifecycleBindingsInjector.injectLifecycleBindings(resultModel, request, (ModelProblemCollector)problems);
        }
        this.importDependencyManagement(resultModel, request, problems, imports);
        this.dependencyManagementInjector.injectManagement(resultModel, request, (ModelProblemCollector)problems);
        this.modelNormalizer.injectDefaultValues(resultModel, request, (ModelProblemCollector)problems);
        if (request.isProcessPlugins()) {
            this.reportConfigurationExpander.expandPluginConfiguration(resultModel, request, (ModelProblemCollector)problems);
            this.reportingConverter.convertReporting(resultModel, request, (ModelProblemCollector)problems);
            this.pluginConfigurationExpander.expandPluginConfiguration(resultModel, request, (ModelProblemCollector)problems);
        }
        this.modelValidator.validateEffectiveModel(resultModel, request, (ModelProblemCollector)problems);
        if (this.hasModelErrors((ModelProblemCollectorExt)problems)) {
            throw problems.newModelBuildingException();
        }
        return result;
    }
    
    @Override
    public Result<? extends Model> buildRawModel(final File pomFile, final int validationLevel, final boolean locationTracking) {
        final ModelBuildingRequest request = (ModelBuildingRequest)new DefaultModelBuildingRequest().setValidationLevel(validationLevel).setLocationTracking(locationTracking);
        final DefaultModelProblemCollector collector = new DefaultModelProblemCollector((ModelBuildingResult)new DefaultModelBuildingResult());
        try {
            return (Result<? extends Model>)Result.newResult((Object)this.readModel(null, pomFile, request, collector), (Iterable)collector.getProblems());
        }
        catch (final ModelBuildingException e) {
            return (Result<? extends Model>)Result.error((Iterable)collector.getProblems());
        }
    }
    
    private Model readModel(ModelSource modelSource, final File pomFile, final ModelBuildingRequest request, final DefaultModelProblemCollector problems) throws ModelBuildingException {
        if (modelSource == null) {
            if (pomFile == null) {
                throw new NullPointerException("neither pomFile nor modelSource can be null");
            }
            modelSource = (ModelSource)new FileModelSource(pomFile);
        }
        problems.setSource(modelSource.getLocation());
        Model model;
        try {
            final boolean strict = request.getValidationLevel() >= 20;
            final InputSource source = request.isLocationTracking() ? new InputSource() : null;
            final Map<String, Object> options = new HashMap<String, Object>();
            options.put("org.apache.maven.model.io.isStrict", strict);
            options.put("org.apache.maven.model.io.inputSource", source);
            options.put("org.apache.maven.model.building.source", modelSource);
            try {
                model = this.modelProcessor.read(modelSource.getInputStream(), options);
            }
            catch (final ModelParseException e) {
                if (!strict) {
                    throw e;
                }
                options.put("org.apache.maven.model.io.isStrict", Boolean.FALSE);
                try {
                    model = this.modelProcessor.read(modelSource.getInputStream(), options);
                }
                catch (final ModelParseException ne) {
                    throw e;
                }
                if (pomFile != null) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.V20).setMessage("Malformed POM " + modelSource.getLocation() + ": " + e.getMessage()).setException((Exception)e));
                }
                else {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.WARNING, ModelProblem.Version.V20).setMessage("Malformed POM " + modelSource.getLocation() + ": " + e.getMessage()).setException((Exception)e));
                }
            }
            if (source != null) {
                source.setModelId(ModelProblemUtils.toId(model));
                source.setLocation(modelSource.getLocation());
            }
        }
        catch (final ModelParseException e2) {
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage("Non-parseable POM " + modelSource.getLocation() + ": " + e2.getMessage()).setException((Exception)e2));
            throw problems.newModelBuildingException();
        }
        catch (final IOException e3) {
            String msg = e3.getMessage();
            if (msg == null || msg.length() <= 0) {
                if (e3.getClass().getName().endsWith("MalformedInputException")) {
                    msg = "Some input bytes do not match the file encoding.";
                }
                else {
                    msg = e3.getClass().getSimpleName();
                }
            }
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage("Non-readable POM " + modelSource.getLocation() + ": " + msg).setException((Exception)e3));
            throw problems.newModelBuildingException();
        }
        model.setPomFile(pomFile);
        problems.setSource(model);
        this.modelValidator.validateRawModel(model, request, (ModelProblemCollector)problems);
        if (this.hasFatalErrors((ModelProblemCollectorExt)problems)) {
            throw problems.newModelBuildingException();
        }
        return model;
    }
    
    private DefaultProfileActivationContext getProfileActivationContext(final ModelBuildingRequest request, final Model rawModel) {
        final DefaultProfileActivationContext context = new DefaultProfileActivationContext();
        context.setActiveProfileIds((List)request.getActiveProfileIds());
        context.setInactiveProfileIds((List)request.getInactiveProfileIds());
        context.setSystemProperties(request.getSystemProperties());
        final Properties userProperties = request.getUserProperties();
        userProperties.computeIfAbsent("packaging", p -> rawModel.getPackaging());
        context.setUserProperties(userProperties);
        context.setProjectDirectory((request.getPomFile() != null) ? request.getPomFile().getParentFile() : null);
        return context;
    }
    
    private void configureResolver(final ModelResolver modelResolver, final Model model, final DefaultModelProblemCollector problems) {
        this.configureResolver(modelResolver, model, problems, false);
    }
    
    private void configureResolver(final ModelResolver modelResolver, final Model model, final DefaultModelProblemCollector problems, final boolean replaceRepositories) {
        if (modelResolver == null) {
            return;
        }
        problems.setSource(model);
        final List<Repository> repositories = model.getRepositories();
        for (final Repository repository : repositories) {
            try {
                modelResolver.addRepository(repository, replaceRepositories);
            }
            catch (final InvalidRepositoryException e) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Invalid repository " + repository.getId() + ": " + e.getMessage()).setLocation(repository.getLocation("")).setException((Exception)e));
            }
        }
    }
    
    private void checkPluginVersions(final List<ModelData> lineage, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        if (request.getValidationLevel() < 20) {
            return;
        }
        final Map<String, Plugin> plugins = new HashMap<String, Plugin>();
        final Map<String, String> versions = new HashMap<String, String>();
        final Map<String, String> managedVersions = new HashMap<String, String>();
        for (int i = lineage.size() - 1; i >= 0; --i) {
            final Model model = lineage.get(i).getModel();
            final Build build = model.getBuild();
            if (build != null) {
                for (final Plugin plugin : build.getPlugins()) {
                    final String key = plugin.getKey();
                    if (versions.get(key) == null) {
                        versions.put(key, plugin.getVersion());
                        plugins.put(key, plugin);
                    }
                }
                final PluginManagement mgmt = build.getPluginManagement();
                if (mgmt != null) {
                    for (final Plugin plugin2 : mgmt.getPlugins()) {
                        final String key2 = plugin2.getKey();
                        if (managedVersions.get(key2) == null) {
                            managedVersions.put(key2, plugin2.getVersion());
                        }
                    }
                }
            }
        }
        for (final String key3 : versions.keySet()) {
            if (versions.get(key3) == null && managedVersions.get(key3) == null) {
                final InputLocation location = plugins.get(key3).getLocation("");
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.WARNING, ModelProblem.Version.V20).setMessage("'build.plugins.plugin.version' for " + key3 + " is missing.").setLocation(location));
            }
        }
    }
    
    private void assembleInheritance(final List<ModelData> lineage, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        for (int i = lineage.size() - 2; i >= 0; --i) {
            final Model parent = lineage.get(i + 1).getModel();
            final Model child = lineage.get(i).getModel();
            this.inheritanceAssembler.assembleModelInheritance(child, parent, request, problems);
        }
    }
    
    private Map<String, Activation> getProfileActivations(final Model model, final boolean clone) {
        final Map<String, Activation> activations = new HashMap<String, Activation>();
        for (final Profile profile : model.getProfiles()) {
            Activation activation = profile.getActivation();
            if (activation == null) {
                continue;
            }
            if (clone) {
                activation = activation.clone();
            }
            activations.put(profile.getId(), activation);
        }
        return activations;
    }
    
    private void injectProfileActivations(final Model model, final Map<String, Activation> activations) {
        for (final Profile profile : model.getProfiles()) {
            final Activation activation = profile.getActivation();
            if (activation == null) {
                continue;
            }
            profile.setActivation(activations.get(profile.getId()));
        }
    }
    
    private Model interpolateModel(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Map<String, Activation> originalActivations = this.getProfileActivations(model, true);
        final Model interpolatedModel = this.modelInterpolator.interpolateModel(model, model.getProjectDirectory(), request, problems);
        if (interpolatedModel.getParent() != null) {
            final StringSearchInterpolator ssi = new StringSearchInterpolator();
            ssi.addValueSource((ValueSource)new MapBasedValueSource((Map)request.getUserProperties()));
            ssi.addValueSource((ValueSource)new MapBasedValueSource((Map)model.getProperties()));
            ssi.addValueSource((ValueSource)new MapBasedValueSource((Map)request.getSystemProperties()));
            try {
                final String interpolated = ssi.interpolate(interpolatedModel.getParent().getVersion());
                interpolatedModel.getParent().setVersion(interpolated);
            }
            catch (final Exception e) {
                final ModelProblemCollectorRequest mpcr = new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Failed to interpolate field: " + interpolatedModel.getParent().getVersion() + " on class: ").setException(e);
                problems.add(mpcr);
            }
        }
        interpolatedModel.setPomFile(model.getPomFile());
        this.injectProfileActivations(model, originalActivations);
        return interpolatedModel;
    }
    
    private ModelData readParent(final Model childModel, final ModelSource childSource, final ModelBuildingRequest request, final DefaultModelProblemCollector problems) throws ModelBuildingException {
        final Parent parent = childModel.getParent();
        ModelData parentData;
        if (parent != null) {
            final String groupId = parent.getGroupId();
            final String artifactId = parent.getArtifactId();
            final String version = parent.getVersion();
            parentData = this.getCache(request.getModelCache(), groupId, artifactId, version, (org.apache.maven.model.building.ModelCacheTag<ModelData>)ModelCacheTag.RAW);
            if (parentData == null) {
                parentData = this.readParentLocally(childModel, childSource, request, problems);
                if (parentData == null) {
                    parentData = this.readParentExternally(childModel, request, problems);
                }
                this.putCache(request.getModelCache(), groupId, artifactId, version, (org.apache.maven.model.building.ModelCacheTag<ModelData>)ModelCacheTag.RAW, parentData);
            }
            else {
                final File pomFile = parentData.getModel().getPomFile();
                if (pomFile != null) {
                    final FileModelSource pomSource = new FileModelSource(pomFile);
                    final ModelSource expectedParentSource = this.getParentPomFile(childModel, childSource);
                    if (expectedParentSource == null || (expectedParentSource instanceof ModelSource2 && !pomSource.equals((Object)expectedParentSource))) {
                        parentData = this.readParentExternally(childModel, request, problems);
                    }
                }
            }
            final Model parentModel = parentData.getModel();
            if (!"pom".equals(parentModel.getPackaging())) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Invalid packaging for parent POM " + ModelProblemUtils.toSourceHint(parentModel) + ", must be \"pom\" but is \"" + parentModel.getPackaging() + "\"").setLocation(parentModel.getLocation("packaging")));
            }
        }
        else {
            parentData = null;
        }
        return parentData;
    }
    
    private ModelData readParentLocally(final Model childModel, final ModelSource childSource, final ModelBuildingRequest request, final DefaultModelProblemCollector problems) throws ModelBuildingException {
        final Parent parent = childModel.getParent();
        final WorkspaceModelResolver resolver = request.getWorkspaceModelResolver();
        ModelSource candidateSource;
        Model candidateModel;
        if (resolver == null) {
            candidateSource = this.getParentPomFile(childModel, childSource);
            if (candidateSource == null) {
                return null;
            }
            File pomFile = null;
            if (candidateSource instanceof FileModelSource) {
                pomFile = ((FileModelSource)candidateSource).getPomFile();
            }
            candidateModel = this.readModel(candidateSource, pomFile, request, problems);
        }
        else {
            try {
                candidateModel = resolver.resolveRawModel(parent.getGroupId(), parent.getArtifactId(), parent.getVersion());
            }
            catch (final UnresolvableModelException e) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage(e.getMessage().toString()).setLocation(parent.getLocation((Object)"")).setException((Exception)e));
                throw problems.newModelBuildingException();
            }
            if (candidateModel == null) {
                return null;
            }
            candidateSource = (ModelSource)new FileModelSource(candidateModel.getPomFile());
        }
        String groupId = candidateModel.getGroupId();
        if (groupId == null && candidateModel.getParent() != null) {
            groupId = candidateModel.getParent().getGroupId();
        }
        final String artifactId = candidateModel.getArtifactId();
        String version = candidateModel.getVersion();
        if (version == null && candidateModel.getParent() != null) {
            version = candidateModel.getParent().getVersion();
        }
        if (groupId == null || !groupId.equals(parent.getGroupId()) || artifactId == null || !artifactId.equals(parent.getArtifactId())) {
            final StringBuilder buffer = new StringBuilder(256);
            buffer.append("'parent.relativePath'");
            if (childModel != problems.getRootModel()) {
                buffer.append(" of POM ").append(ModelProblemUtils.toSourceHint(childModel));
            }
            buffer.append(" points at ").append(groupId).append(':').append(artifactId);
            buffer.append(" instead of ").append(parent.getGroupId()).append(':');
            buffer.append(parent.getArtifactId()).append(", please verify your project structure");
            problems.setSource(childModel);
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.WARNING, ModelProblem.Version.BASE).setMessage(buffer.toString()).setLocation(parent.getLocation((Object)"")));
            return null;
        }
        if (version != null && parent.getVersion() != null && !version.equals(parent.getVersion())) {
            try {
                final VersionRange parentRange = VersionRange.createFromVersionSpec(parent.getVersion());
                if (!parentRange.hasRestrictions()) {
                    return null;
                }
                if (!parentRange.containsVersion((ArtifactVersion)new DefaultArtifactVersion(version))) {
                    return null;
                }
                final String rawChildModelVersion = childModel.getVersion();
                if (rawChildModelVersion == null) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.V31).setMessage("Version must be a constant").setLocation(childModel.getLocation("")));
                }
                else if (this.rawChildVersionReferencesParent(rawChildModelVersion)) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.V31).setMessage("Version must be a constant").setLocation(childModel.getLocation("version")));
                }
            }
            catch (final InvalidVersionSpecificationException e2) {
                return null;
            }
        }
        final ModelData parentData = new ModelData(candidateSource, candidateModel, groupId, artifactId, version);
        return parentData;
    }
    
    private boolean rawChildVersionReferencesParent(final String rawChildModelVersion) {
        return rawChildModelVersion.equals("${pom.version}") || rawChildModelVersion.equals("${project.version}") || rawChildModelVersion.equals("${pom.parent.version}") || rawChildModelVersion.equals("${project.parent.version}");
    }
    
    private ModelSource getParentPomFile(final Model childModel, final ModelSource source) {
        if (!(source instanceof ModelSource2)) {
            return null;
        }
        final String parentPath = childModel.getParent().getRelativePath();
        if (parentPath == null || parentPath.length() <= 0) {
            return null;
        }
        return (ModelSource)((ModelSource2)source).getRelatedSource(parentPath);
    }
    
    private ModelData readParentExternally(final Model childModel, final ModelBuildingRequest request, final DefaultModelProblemCollector problems) throws ModelBuildingException {
        problems.setSource(childModel);
        final Parent parent = childModel.getParent().clone();
        final String groupId = parent.getGroupId();
        final String artifactId = parent.getArtifactId();
        final String version = parent.getVersion();
        final ModelResolver modelResolver = request.getModelResolver();
        Objects.requireNonNull(modelResolver, String.format("request.modelResolver cannot be null (parent POM %s and POM %s)", ModelProblemUtils.toId(groupId, artifactId, version), ModelProblemUtils.toSourceHint(childModel)));
        ModelSource modelSource;
        try {
            modelSource = modelResolver.resolveModel(parent);
        }
        catch (final UnresolvableModelException e) {
            final StringBuilder buffer = new StringBuilder(256);
            buffer.append("Non-resolvable parent POM");
            if (!this.containsCoordinates(e.getMessage(), groupId, artifactId, version)) {
                buffer.append(' ').append(ModelProblemUtils.toId(groupId, artifactId, version));
            }
            if (childModel != problems.getRootModel()) {
                buffer.append(" for ").append(ModelProblemUtils.toId(childModel));
            }
            buffer.append(": ").append(e.getMessage());
            if (childModel.getProjectDirectory() != null) {
                if (parent.getRelativePath() == null || parent.getRelativePath().length() <= 0) {
                    buffer.append(" and 'parent.relativePath' points at no local POM");
                }
                else {
                    buffer.append(" and 'parent.relativePath' points at wrong local POM");
                }
            }
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage(buffer.toString()).setLocation(parent.getLocation((Object)"")).setException((Exception)e));
            throw problems.newModelBuildingException();
        }
        ModelBuildingRequest lenientRequest = request;
        if (request.getValidationLevel() > 20) {
            lenientRequest = (ModelBuildingRequest)new DefaultModelBuilder.DefaultModelBuilder$1(this, request);
        }
        final Model parentModel = this.readModel(modelSource, null, lenientRequest, problems);
        if (!parent.getVersion().equals(version)) {
            final String rawChildModelVersion = childModel.getVersion();
            if (rawChildModelVersion == null) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.V31).setMessage("Version must be a constant").setLocation(childModel.getLocation("")));
            }
            else if (this.rawChildVersionReferencesParent(rawChildModelVersion)) {
                problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.V31).setMessage("Version must be a constant").setLocation(childModel.getLocation("version")));
            }
        }
        final ModelData parentData = new ModelData(modelSource, parentModel, parent.getGroupId(), parent.getArtifactId(), parent.getVersion());
        return parentData;
    }
    
    private Model getSuperModel() {
        return this.superPomProvider.getSuperModel("4.0.0").clone();
    }
    
    private void importDependencyManagement(final Model model, final ModelBuildingRequest request, final DefaultModelProblemCollector problems, final Collection<String> importIds) {
        final DependencyManagement depMgmt = model.getDependencyManagement();
        if (depMgmt == null) {
            return;
        }
        final String importing = model.getGroupId() + ':' + model.getArtifactId() + ':' + model.getVersion();
        importIds.add(importing);
        final WorkspaceModelResolver workspaceResolver = request.getWorkspaceModelResolver();
        final ModelResolver modelResolver = request.getModelResolver();
        ModelBuildingRequest importRequest = null;
        List<DependencyManagement> importMgmts = null;
        final Iterator<Dependency> it = depMgmt.getDependencies().iterator();
        while (it.hasNext()) {
            final Dependency dependency = it.next();
            if ("pom".equals(dependency.getType())) {
                if (!"import".equals(dependency.getScope())) {
                    continue;
                }
                it.remove();
                final String groupId = dependency.getGroupId();
                final String artifactId = dependency.getArtifactId();
                final String version = dependency.getVersion();
                if (groupId == null || groupId.length() <= 0) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("'dependencyManagement.dependencies.dependency.groupId' for " + dependency.getManagementKey() + " is missing.").setLocation(dependency.getLocation((Object)"")));
                }
                else if (artifactId == null || artifactId.length() <= 0) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("'dependencyManagement.dependencies.dependency.artifactId' for " + dependency.getManagementKey() + " is missing.").setLocation(dependency.getLocation((Object)"")));
                }
                else if (version == null || version.length() <= 0) {
                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("'dependencyManagement.dependencies.dependency.version' for " + dependency.getManagementKey() + " is missing.").setLocation(dependency.getLocation((Object)"")));
                }
                else {
                    final String imported = groupId + ':' + artifactId + ':' + version;
                    if (importIds.contains(imported)) {
                        String message = "The dependencies of type=pom and with scope=import form a cycle: ";
                        for (final String modelId : importIds) {
                            message = message + modelId + " -> ";
                        }
                        message += imported;
                        problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage(message));
                    }
                    else {
                        DependencyManagement importMgmt = this.getCache(request.getModelCache(), groupId, artifactId, version, (org.apache.maven.model.building.ModelCacheTag<DependencyManagement>)ModelCacheTag.IMPORT);
                        if (importMgmt == null) {
                            if (workspaceResolver == null && modelResolver == null) {
                                throw new NullPointerException(String.format("request.workspaceModelResolver and request.modelResolver cannot be null (parent POM %s and POM %s)", ModelProblemUtils.toId(groupId, artifactId, version), ModelProblemUtils.toSourceHint(model)));
                            }
                            Model importModel = null;
                            if (workspaceResolver != null) {
                                try {
                                    importModel = workspaceResolver.resolveEffectiveModel(groupId, artifactId, version);
                                }
                                catch (final UnresolvableModelException e) {
                                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.FATAL, ModelProblem.Version.BASE).setMessage(e.getMessage().toString()).setException((Exception)e));
                                    continue;
                                }
                            }
                            if (importModel == null) {
                                ModelSource importSource;
                                try {
                                    importSource = modelResolver.resolveModel(groupId, artifactId, version);
                                }
                                catch (final UnresolvableModelException e2) {
                                    final StringBuilder buffer = new StringBuilder(256);
                                    buffer.append("Non-resolvable import POM");
                                    if (!this.containsCoordinates(e2.getMessage(), groupId, artifactId, version)) {
                                        buffer.append(' ').append(ModelProblemUtils.toId(groupId, artifactId, version));
                                    }
                                    buffer.append(": ").append(e2.getMessage());
                                    problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage(buffer.toString()).setLocation(dependency.getLocation((Object)"")).setException((Exception)e2));
                                    continue;
                                }
                                if (importRequest == null) {
                                    importRequest = (ModelBuildingRequest)new DefaultModelBuildingRequest();
                                    importRequest.setValidationLevel(0);
                                    importRequest.setModelCache(request.getModelCache());
                                    importRequest.setSystemProperties(request.getSystemProperties());
                                    importRequest.setUserProperties(request.getUserProperties());
                                    importRequest.setLocationTracking(request.isLocationTracking());
                                }
                                importRequest.setModelSource(importSource);
                                importRequest.setModelResolver(modelResolver.newCopy());
                                ModelBuildingResult importResult;
                                try {
                                    importResult = this.build(importRequest, importIds);
                                }
                                catch (final ModelBuildingException e3) {
                                    problems.addAll((List)e3.getProblems());
                                    continue;
                                }
                                problems.addAll((List)importResult.getProblems());
                                importModel = importResult.getEffectiveModel();
                            }
                            importMgmt = importModel.getDependencyManagement();
                            if (importMgmt == null) {
                                importMgmt = new DependencyManagement();
                            }
                            this.putCache(request.getModelCache(), groupId, artifactId, version, (org.apache.maven.model.building.ModelCacheTag<DependencyManagement>)ModelCacheTag.IMPORT, importMgmt);
                        }
                        if (importMgmts == null) {
                            importMgmts = new ArrayList<DependencyManagement>();
                        }
                        importMgmts.add(importMgmt);
                    }
                }
            }
        }
        importIds.remove(importing);
        this.dependencyManagementImporter.importManagement(model, importMgmts, request, (ModelProblemCollector)problems);
    }
    
    private <T> void putCache(final ModelCache modelCache, final String groupId, final String artifactId, final String version, final ModelCacheTag<T> tag, final T data) {
        if (modelCache != null) {
            modelCache.put(groupId, artifactId, version, tag.getName(), tag.intoCache((Object)data));
        }
    }
    
    private <T> T getCache(final ModelCache modelCache, final String groupId, final String artifactId, final String version, final ModelCacheTag<T> tag) {
        if (modelCache != null) {
            final Object data = modelCache.get(groupId, artifactId, version, tag.getName());
            if (data != null) {
                return (T)tag.fromCache(tag.getType().cast(data));
            }
        }
        return null;
    }
    
    private void fireEvent(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems, final ModelBuildingEventCatapult catapult) throws ModelBuildingException {
        final ModelBuildingListener listener = request.getModelBuildingListener();
        if (listener != null) {
            final ModelBuildingEvent event = (ModelBuildingEvent)new DefaultModelBuildingEvent(model, request, problems);
            catapult.fire(listener, event);
        }
    }
    
    private boolean containsCoordinates(final String message, final String groupId, final String artifactId, final String version) {
        return message != null && (groupId == null || message.contains(groupId)) && (artifactId == null || message.contains(artifactId)) && (version == null || message.contains(version));
    }
    
    protected boolean hasModelErrors(final ModelProblemCollectorExt problems) {
        if (problems instanceof DefaultModelProblemCollector) {
            return ((DefaultModelProblemCollector)problems).hasErrors();
        }
        throw new IllegalStateException();
    }
    
    protected boolean hasFatalErrors(final ModelProblemCollectorExt problems) {
        if (problems instanceof DefaultModelProblemCollector) {
            return ((DefaultModelProblemCollector)problems).hasFatalErrors();
        }
        throw new IllegalStateException();
    }
}
