// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.validation;

import org.apache.maven.model.InputLocation;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import java.util.Arrays;
import org.apache.maven.model.Resource;
import org.apache.maven.model.Exclusion;
import java.io.File;
import java.util.Objects;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Repository;
import org.apache.maven.model.ReportPlugin;
import org.codehaus.plexus.util.StringUtils;
import java.util.Map;
import org.apache.maven.model.PluginExecution;
import java.util.HashMap;
import org.apache.maven.model.Plugin;
import java.util.regex.Matcher;
import org.apache.maven.model.ActivationFile;
import org.apache.maven.model.Activation;
import org.apache.maven.model.BuildBase;
import java.util.Iterator;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Build;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Dependency;
import java.util.List;
import org.apache.maven.model.InputLocationTracker;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Inject;
import java.util.HashSet;
import org.apache.maven.model.interpolation.ModelVersionProcessor;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelValidator implements ModelValidator
{
    private static final Pattern CI_FRIENDLY_EXPRESSION;
    private static final Pattern EXPRESSION_PROJECT_NAME_PATTERN;
    private static final String ILLEGAL_FS_CHARS = "\\/:\"<>|?*";
    private static final String ILLEGAL_VERSION_CHARS = "\\/:\"<>|?*";
    private static final String ILLEGAL_REPO_ID_CHARS = "\\/:\"<>|?*";
    private static final String EMPTY = "";
    private final Set<String> validIds;
    private ModelVersionProcessor versionProcessor;
    
    @Inject
    public DefaultModelValidator(final ModelVersionProcessor versionProcessor) {
        this.validIds = new HashSet<String>();
        this.versionProcessor = versionProcessor;
    }
    
    @Override
    public void validateRawModel(final Model m, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Parent parent = m.getParent();
        if (parent != null) {
            this.validateStringNotEmpty("parent.groupId", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.BASE, parent.getGroupId(), (InputLocationTracker)parent);
            this.validateStringNotEmpty("parent.artifactId", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.BASE, parent.getArtifactId(), (InputLocationTracker)parent);
            this.validateStringNotEmpty("parent.version", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.BASE, parent.getVersion(), (InputLocationTracker)parent);
            if (equals(parent.getGroupId(), m.getGroupId()) && equals(parent.getArtifactId(), m.getArtifactId())) {
                addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.BASE, "parent.artifactId", null, "must be changed, the parent element cannot have the same groupId:artifactId as the project.", (InputLocationTracker)parent);
            }
            if (equals("LATEST", parent.getVersion()) || equals("RELEASE", parent.getVersion())) {
                addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.BASE, "parent.version", null, "is either LATEST or RELEASE (both of them are being deprecated)", (InputLocationTracker)parent);
            }
        }
        if (request.getValidationLevel() >= 20) {
            final ModelProblem.Severity errOn30 = getSeverity(request, 30);
            this.validateStringNotEmpty("modelVersion", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, m.getModelVersion(), m);
            this.validateModelVersion(problems, m.getModelVersion(), m, "4.0.0");
            this.validateStringNoExpression("groupId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, m.getGroupId(), m);
            if (parent == null) {
                this.validateStringNotEmpty("groupId", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, m.getGroupId(), m);
            }
            this.validateStringNoExpression("artifactId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, m.getArtifactId(), m);
            this.validateStringNotEmpty("artifactId", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, m.getArtifactId(), m);
            this.validateVersionNoExpression("version", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, m.getVersion(), m);
            if (parent == null) {
                this.validateStringNotEmpty("version", problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, m.getVersion(), m);
            }
            this.validate20RawDependencies(problems, m.getDependencies(), "dependencies.dependency.", "", request);
            this.validate20RawDependenciesSelfReferencing(problems, m, m.getDependencies(), "dependencies.dependency", request);
            if (m.getDependencyManagement() != null) {
                this.validate20RawDependencies(problems, m.getDependencyManagement().getDependencies(), "dependencyManagement.dependencies.dependency.", "", request);
            }
            this.validateRawRepositories(problems, m.getRepositories(), "repositories.repository.", "", request);
            this.validateRawRepositories(problems, m.getPluginRepositories(), "pluginRepositories.pluginRepository.", "", request);
            final Build build = m.getBuild();
            if (build != null) {
                this.validate20RawPlugins(problems, build.getPlugins(), "build.plugins.plugin.", "", request);
                final PluginManagement mgmt = build.getPluginManagement();
                if (mgmt != null) {
                    this.validate20RawPlugins(problems, mgmt.getPlugins(), "build.pluginManagement.plugins.plugin.", "", request);
                }
            }
            final Set<String> profileIds = new HashSet<String>();
            for (final Profile profile : m.getProfiles()) {
                final String prefix = "profiles.profile[" + profile.getId() + "].";
                if (!profileIds.add(profile.getId())) {
                    addViolation(problems, errOn30, ModelProblem.Version.V20, "profiles.profile.id", null, "must be unique but found duplicate profile with id " + profile.getId(), profile);
                }
                this.validate30RawProfileActivation(problems, profile.getActivation(), prefix);
                this.validate20RawDependencies(problems, profile.getDependencies(), prefix, "dependencies.dependency.", request);
                if (profile.getDependencyManagement() != null) {
                    this.validate20RawDependencies(problems, profile.getDependencyManagement().getDependencies(), prefix, "dependencyManagement.dependencies.dependency.", request);
                }
                this.validateRawRepositories(problems, profile.getRepositories(), prefix, "repositories.repository.", request);
                this.validateRawRepositories(problems, profile.getPluginRepositories(), prefix, "pluginRepositories.pluginRepository.", request);
                final BuildBase buildBase = profile.getBuild();
                if (buildBase != null) {
                    this.validate20RawPlugins(problems, buildBase.getPlugins(), prefix, "plugins.plugin.", request);
                    final PluginManagement mgmt2 = buildBase.getPluginManagement();
                    if (mgmt2 == null) {
                        continue;
                    }
                    this.validate20RawPlugins(problems, mgmt2.getPlugins(), prefix, "pluginManagement.plugins.plugin.", request);
                }
            }
        }
    }
    
    private void validate30RawProfileActivation(final ModelProblemCollector problems, final Activation activation, final String prefix) {
        if (activation == null || activation.getFile() == null) {
            return;
        }
        final ActivationFile file = activation.getFile();
        String path;
        String location;
        if (file.getExists() != null && !file.getExists().isEmpty()) {
            path = file.getExists();
            location = "exists";
        }
        else {
            if (file.getMissing() == null || file.getMissing().isEmpty()) {
                return;
            }
            path = file.getMissing();
            location = "missing";
        }
        if (this.hasProjectExpression(path)) {
            final Matcher matcher = DefaultModelValidator.EXPRESSION_PROJECT_NAME_PATTERN.matcher(path);
            while (matcher.find()) {
                final String propertyName = matcher.group(0);
                if (!"${project.basedir}".equals(propertyName)) {
                    addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V30, prefix + "activation.file." + location, null, "Failed to interpolate file location " + path + ": " + propertyName + " expressions are not supported during profile activation.", file.getLocation((Object)location));
                }
            }
        }
    }
    
    private void validate20RawPlugins(final ModelProblemCollector problems, final List<Plugin> plugins, final String prefix, final String prefix2, final ModelBuildingRequest request) {
        final ModelProblem.Severity errOn31 = getSeverity(request, 31);
        final Map<String, Plugin> index = new HashMap<String, Plugin>();
        for (final Plugin plugin : plugins) {
            if (plugin.getGroupId() == null || (plugin.getGroupId() != null && plugin.getGroupId().trim().isEmpty())) {
                addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "groupId of a plugin must be defined. ", plugin);
            }
            if (plugin.getArtifactId() == null || (plugin.getArtifactId() != null && plugin.getArtifactId().trim().isEmpty())) {
                addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "artifactId of a plugin must be defined. ", plugin);
            }
            if (plugin.getVersion() != null && plugin.getVersion().trim().isEmpty()) {
                addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "version of a plugin must be defined. ", plugin);
            }
            final String key = plugin.getKey();
            final Plugin existing = index.get(key);
            if (existing != null) {
                addViolation(problems, errOn31, ModelProblem.Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "must be unique but found duplicate declaration of plugin " + key, plugin);
            }
            else {
                index.put(key, plugin);
            }
            final Set<String> executionIds = new HashSet<String>();
            for (final PluginExecution exec : plugin.getExecutions()) {
                if (!executionIds.add(exec.getId())) {
                    addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, prefix + prefix2 + "[" + plugin.getKey() + "].executions.execution.id", null, "must be unique but found duplicate execution with id " + exec.getId(), exec);
                }
            }
        }
    }
    
    @Override
    public void validateEffectiveModel(final Model m, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        this.validateStringNotEmpty("modelVersion", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, m.getModelVersion(), m);
        this.validateId("groupId", problems, m.getGroupId(), m);
        this.validateId("artifactId", problems, m.getArtifactId(), m);
        this.validateStringNotEmpty("packaging", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, m.getPackaging(), m);
        if (!m.getModules().isEmpty()) {
            if (!"pom".equals(m.getPackaging())) {
                addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, "packaging", null, "with value '" + m.getPackaging() + "' is invalid. Aggregator projects require 'pom' as packaging.", m);
            }
            for (int i = 0, n = m.getModules().size(); i < n; ++i) {
                final String module = m.getModules().get(i);
                if (StringUtils.isBlank(module)) {
                    addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, "modules.module[" + i + "]", null, "has been specified without a path to the project directory.", m.getLocation("modules"));
                }
            }
        }
        this.validateStringNotEmpty("version", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, m.getVersion(), m);
        final ModelProblem.Severity errOn30 = getSeverity(request, 30);
        this.validateEffectiveDependencies(problems, m, m.getDependencies(), false, request);
        final DependencyManagement mgmt = m.getDependencyManagement();
        if (mgmt != null) {
            this.validateEffectiveDependencies(problems, m, mgmt.getDependencies(), true, request);
        }
        if (request.getValidationLevel() >= 20) {
            final Set<String> modules = new HashSet<String>();
            for (int j = 0, n2 = m.getModules().size(); j < n2; ++j) {
                final String module2 = m.getModules().get(j);
                if (!modules.add(module2)) {
                    addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, "modules.module[" + j + "]", null, "specifies duplicate child module " + module2, m.getLocation("modules"));
                }
            }
            final ModelProblem.Severity errOn31 = getSeverity(request, 31);
            this.validateBannedCharacters("", "version", problems, errOn31, ModelProblem.Version.V20, m.getVersion(), null, m, "\\/:\"<>|?*");
            this.validate20ProperSnapshotVersion("version", problems, errOn31, ModelProblem.Version.V20, m.getVersion(), null, m);
            final Build build = m.getBuild();
            if (build != null) {
                for (final Plugin p : build.getPlugins()) {
                    this.validateStringNotEmpty("build.plugins.plugin.artifactId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, p.getArtifactId(), p);
                    this.validateStringNotEmpty("build.plugins.plugin.groupId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, p.getGroupId(), p);
                    this.validate20PluginVersion("build.plugins.plugin.version", problems, p.getVersion(), p.getKey(), p, request);
                    this.validateBoolean("build.plugins.plugin.inherited", "", problems, errOn30, ModelProblem.Version.V20, p.getInherited(), p.getKey(), p);
                    this.validateBoolean("build.plugins.plugin.extensions", "", problems, errOn30, ModelProblem.Version.V20, p.getExtensions(), p.getKey(), p);
                    this.validate20EffectivePluginDependencies(problems, p, request);
                }
                this.validate20RawResources(problems, build.getResources(), "build.resources.resource.", request);
                this.validate20RawResources(problems, build.getTestResources(), "build.testResources.testResource.", request);
            }
            final Reporting reporting = m.getReporting();
            if (reporting != null) {
                for (final ReportPlugin p2 : reporting.getPlugins()) {
                    this.validateStringNotEmpty("reporting.plugins.plugin.artifactId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, p2.getArtifactId(), p2);
                    this.validateStringNotEmpty("reporting.plugins.plugin.groupId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, p2.getGroupId(), p2);
                }
            }
            for (final Repository repository : m.getRepositories()) {
                this.validate20EffectiveRepository(problems, repository, "repositories.repository.", request);
            }
            for (final Repository repository : m.getPluginRepositories()) {
                this.validate20EffectiveRepository(problems, repository, "pluginRepositories.pluginRepository.", request);
            }
            final DistributionManagement distMgmt = m.getDistributionManagement();
            if (distMgmt != null) {
                if (distMgmt.getStatus() != null) {
                    addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, "distributionManagement.status", null, "must not be specified.", (InputLocationTracker)distMgmt);
                }
                this.validate20EffectiveRepository(problems, distMgmt.getRepository(), "distributionManagement.repository.", request);
                this.validate20EffectiveRepository(problems, distMgmt.getSnapshotRepository(), "distributionManagement.snapshotRepository.", request);
            }
        }
    }
    
    private void validate20RawDependencies(final ModelProblemCollector problems, final List<Dependency> dependencies, final String prefix, final String prefix2, final ModelBuildingRequest request) {
        final ModelProblem.Severity errOn30 = getSeverity(request, 30);
        final ModelProblem.Severity errOn31 = getSeverity(request, 31);
        final Map<String, Dependency> index = new HashMap<String, Dependency>();
        for (final Dependency dependency : dependencies) {
            final String key = dependency.getManagementKey();
            if ("import".equals(dependency.getScope())) {
                if (!"pom".equals(dependency.getType())) {
                    addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, prefix + prefix2 + "type", key, "must be 'pom' to import the managed dependencies.", (InputLocationTracker)dependency);
                }
                else if (StringUtils.isNotEmpty(dependency.getClassifier())) {
                    addViolation(problems, errOn30, ModelProblem.Version.V20, prefix + prefix2 + "classifier", key, "must be empty, imported POM cannot have a classifier.", (InputLocationTracker)dependency);
                }
            }
            else if ("system".equals(dependency.getScope())) {
                if (request.getValidationLevel() >= 31) {
                    addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V31, prefix + prefix2 + "scope", key, "declares usage of deprecated 'system' scope ", (InputLocationTracker)dependency);
                }
                final String sysPath = dependency.getSystemPath();
                if (StringUtils.isNotEmpty(sysPath)) {
                    if (!this.hasExpression(sysPath)) {
                        addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, prefix + prefix2 + "systemPath", key, "should use a variable instead of a hard-coded path " + sysPath, (InputLocationTracker)dependency);
                    }
                    else if (sysPath.contains("${basedir}") || sysPath.contains("${project.basedir}")) {
                        addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, prefix + prefix2 + "systemPath", key, "should not point at files within the project directory, " + sysPath + " will be unresolvable by dependent projects", (InputLocationTracker)dependency);
                    }
                }
            }
            if (equals("LATEST", dependency.getVersion()) || equals("RELEASE", dependency.getVersion())) {
                addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.BASE, prefix + prefix2 + "version", key, "is either LATEST or RELEASE (both of them are being deprecated)", (InputLocationTracker)dependency);
            }
            final Dependency existing = index.get(key);
            if (existing != null) {
                String msg;
                if (equals(existing.getVersion(), dependency.getVersion())) {
                    msg = "duplicate declaration of version " + Objects.toString(dependency.getVersion(), "(?)");
                }
                else {
                    msg = "version " + Objects.toString(existing.getVersion(), "(?)") + " vs " + Objects.toString(dependency.getVersion(), "(?)");
                }
                addViolation(problems, errOn31, ModelProblem.Version.V20, prefix + prefix2 + "(groupId:artifactId:type:classifier)", null, "must be unique: " + key + " -> " + msg, (InputLocationTracker)dependency);
            }
            else {
                index.put(key, dependency);
            }
        }
    }
    
    private void validate20RawDependenciesSelfReferencing(final ModelProblemCollector problems, final Model m, final List<Dependency> dependencies, final String prefix, final ModelBuildingRequest request) {
        for (final Dependency dependency : dependencies) {
            final String key = dependency.getGroupId() + ":" + dependency.getArtifactId() + ":" + dependency.getVersion() + ((dependency.getClassifier() != null) ? (":" + dependency.getClassifier()) : "");
            final String mKey = m.getGroupId() + ":" + m.getArtifactId() + ":" + m.getVersion();
            if (key.equals(mKey)) {
                addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V31, prefix + "[" + key + "]", key, "is referencing itself.", (InputLocationTracker)dependency);
            }
        }
    }
    
    private void validateEffectiveDependencies(final ModelProblemCollector problems, final Model m, final List<Dependency> dependencies, final boolean management, final ModelBuildingRequest request) {
        final ModelProblem.Severity errOn30 = getSeverity(request, 30);
        final String prefix = management ? "dependencyManagement.dependencies.dependency." : "dependencies.dependency.";
        for (final Dependency d : dependencies) {
            this.validateEffectiveDependency(problems, d, management, prefix, request);
            if (request.getValidationLevel() >= 20) {
                this.validateBoolean(prefix, "optional", problems, errOn30, ModelProblem.Version.V20, d.getOptional(), d.getManagementKey(), (InputLocationTracker)d);
                if (!management) {
                    this.validateVersion(prefix, "version", problems, errOn30, ModelProblem.Version.V20, d.getVersion(), d.getManagementKey(), (InputLocationTracker)d);
                    this.validateEnum(prefix, "scope", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, d.getScope(), d.getManagementKey(), (InputLocationTracker)d, "provided", "compile", "runtime", "test", "system");
                    this.validateEffectiveModelAgainstDependency(prefix, problems, m, d, request);
                }
                else {
                    this.validateEnum(prefix, "scope", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, d.getScope(), d.getManagementKey(), (InputLocationTracker)d, "provided", "compile", "runtime", "test", "system", "import");
                }
            }
        }
    }
    
    private void validateEffectiveModelAgainstDependency(final String prefix, final ModelProblemCollector problems, final Model m, final Dependency d, final ModelBuildingRequest request) {
        final String key = d.getGroupId() + ":" + d.getArtifactId() + ":" + d.getVersion() + ((d.getClassifier() != null) ? (":" + d.getClassifier()) : "");
        final String mKey = m.getGroupId() + ":" + m.getArtifactId() + ":" + m.getVersion();
        if (key.equals(mKey)) {
            addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V31, prefix + "[" + key + "]", key, "is referencing itself.", (InputLocationTracker)d);
        }
    }
    
    private void validate20EffectivePluginDependencies(final ModelProblemCollector problems, final Plugin plugin, final ModelBuildingRequest request) {
        final List<Dependency> dependencies = plugin.getDependencies();
        if (!dependencies.isEmpty()) {
            final String prefix = "build.plugins.plugin[" + plugin.getKey() + "].dependencies.dependency.";
            final ModelProblem.Severity errOn30 = getSeverity(request, 30);
            for (final Dependency d : dependencies) {
                this.validateEffectiveDependency(problems, d, false, prefix, request);
                this.validateVersion(prefix, "version", problems, errOn30, ModelProblem.Version.BASE, d.getVersion(), d.getManagementKey(), (InputLocationTracker)d);
                this.validateEnum(prefix, "scope", problems, errOn30, ModelProblem.Version.BASE, d.getScope(), d.getManagementKey(), (InputLocationTracker)d, "compile", "runtime", "system");
            }
        }
    }
    
    private void validateEffectiveDependency(final ModelProblemCollector problems, final Dependency d, final boolean management, final String prefix, final ModelBuildingRequest request) {
        this.validateId(prefix, "artifactId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, d.getArtifactId(), d.getManagementKey(), (InputLocationTracker)d);
        this.validateId(prefix, "groupId", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, d.getGroupId(), d.getManagementKey(), (InputLocationTracker)d);
        if (!management) {
            this.validateStringNotEmpty(prefix, "type", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, d.getType(), d.getManagementKey(), (InputLocationTracker)d);
            this.validateDependencyVersion(problems, d, prefix);
        }
        if ("system".equals(d.getScope())) {
            String systemPath = d.getSystemPath();
            if (StringUtils.isEmpty(systemPath)) {
                addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, prefix + "systemPath", d.getManagementKey(), "is missing.", (InputLocationTracker)d);
            }
            else {
                final File sysFile = new File(systemPath);
                if (!sysFile.isAbsolute()) {
                    addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, prefix + "systemPath", d.getManagementKey(), "must specify an absolute path but is " + systemPath, (InputLocationTracker)d);
                }
                else if (!sysFile.isFile()) {
                    String msg = "refers to a non-existing file " + sysFile.getAbsolutePath();
                    systemPath = systemPath.replace('/', File.separatorChar).replace('\\', File.separatorChar);
                    final String jdkHome = request.getSystemProperties().getProperty("java.home", "") + File.separator + "..";
                    if (systemPath.startsWith(jdkHome)) {
                        msg += ". Please verify that you run Maven using a JDK and not just a JRE.";
                    }
                    addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.BASE, prefix + "systemPath", d.getManagementKey(), msg, (InputLocationTracker)d);
                }
            }
        }
        else if (StringUtils.isNotEmpty(d.getSystemPath())) {
            addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, prefix + "systemPath", d.getManagementKey(), "must be omitted. This field may only be specified for a dependency with system scope.", (InputLocationTracker)d);
        }
        if (request.getValidationLevel() >= 20) {
            for (final Exclusion exclusion : d.getExclusions()) {
                if (request.getValidationLevel() < 30) {
                    this.validateId(prefix, "exclusions.exclusion.groupId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, exclusion.getGroupId(), d.getManagementKey(), (InputLocationTracker)exclusion);
                    this.validateId(prefix, "exclusions.exclusion.artifactId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, exclusion.getArtifactId(), d.getManagementKey(), (InputLocationTracker)exclusion);
                }
                else {
                    this.validateIdWithWildcards(prefix, "exclusions.exclusion.groupId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V30, exclusion.getGroupId(), d.getManagementKey(), (InputLocationTracker)exclusion);
                    this.validateIdWithWildcards(prefix, "exclusions.exclusion.artifactId", problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V30, exclusion.getArtifactId(), d.getManagementKey(), (InputLocationTracker)exclusion);
                }
            }
        }
    }
    
    protected void validateDependencyVersion(final ModelProblemCollector problems, final Dependency d, final String prefix) {
        this.validateStringNotEmpty(prefix, "version", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, d.getVersion(), d.getManagementKey(), (InputLocationTracker)d);
    }
    
    private void validateRawRepositories(final ModelProblemCollector problems, final List<Repository> repositories, final String prefix, final String prefix2, final ModelBuildingRequest request) {
        final Map<String, Repository> index = new HashMap<String, Repository>();
        for (final Repository repository : repositories) {
            this.validateStringNotEmpty(prefix, prefix2, "id", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, repository.getId(), null, repository);
            this.validateStringNotEmpty(prefix, prefix2, "[" + repository.getId() + "].url", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, repository.getUrl(), null, repository);
            final String key = repository.getId();
            final Repository existing = index.get(key);
            if (existing != null) {
                final ModelProblem.Severity errOn30 = getSeverity(request, 30);
                addViolation(problems, errOn30, ModelProblem.Version.V20, prefix + prefix2 + "id", null, "must be unique: " + repository.getId() + " -> " + existing.getUrl() + " vs " + repository.getUrl(), repository);
            }
            else {
                index.put(key, repository);
            }
        }
    }
    
    private void validate20EffectiveRepository(final ModelProblemCollector problems, final Repository repository, final String prefix, final ModelBuildingRequest request) {
        if (repository != null) {
            final ModelProblem.Severity errOn31 = getSeverity(request, 31);
            this.validateBannedCharacters(prefix, "id", problems, errOn31, ModelProblem.Version.V20, repository.getId(), null, repository, "\\/:\"<>|?*");
            if ("local".equals(repository.getId())) {
                addViolation(problems, errOn31, ModelProblem.Version.V20, prefix + "id", null, "must not be 'local', this identifier is reserved for the local repository, using it for other repositories will corrupt your repository metadata.", repository);
            }
            if ("legacy".equals(repository.getLayout())) {
                addViolation(problems, ModelProblem.Severity.WARNING, ModelProblem.Version.V20, prefix + "layout", repository.getId(), "uses the unsupported value 'legacy', artifact resolution might fail.", repository);
            }
        }
    }
    
    private void validate20RawResources(final ModelProblemCollector problems, final List<Resource> resources, final String prefix, final ModelBuildingRequest request) {
        final ModelProblem.Severity errOn30 = getSeverity(request, 30);
        for (final Resource resource : resources) {
            this.validateStringNotEmpty(prefix, "directory", problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, resource.getDirectory(), null, resource);
            this.validateBoolean(prefix, "filtering", problems, errOn30, ModelProblem.Version.V20, resource.getFiltering(), resource.getDirectory(), resource);
        }
    }
    
    private boolean validateId(final String fieldName, final ModelProblemCollector problems, final String id, final InputLocationTracker tracker) {
        return this.validateId("", fieldName, problems, ModelProblem.Severity.ERROR, ModelProblem.Version.BASE, id, null, tracker);
    }
    
    private boolean validateId(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String id, final String sourceHint, final InputLocationTracker tracker) {
        if (this.validIds.contains(id)) {
            return true;
        }
        if (!this.validateStringNotEmpty(prefix, fieldName, problems, severity, version, id, sourceHint, tracker)) {
            return false;
        }
        if (!this.isValidId(id)) {
            addViolation(problems, severity, version, prefix + fieldName, sourceHint, "with value '" + id + "' does not match a valid id pattern.", tracker);
            return false;
        }
        this.validIds.add(id);
        return true;
    }
    
    private boolean isValidId(final String id) {
        for (int i = 0; i < id.length(); ++i) {
            final char c = id.charAt(i);
            if (!this.isValidIdCharacter(c)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean isValidIdCharacter(final char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.';
    }
    
    private boolean validateIdWithWildcards(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String id, final String sourceHint, final InputLocationTracker tracker) {
        if (!this.validateStringNotEmpty(prefix, fieldName, problems, severity, version, id, sourceHint, tracker)) {
            return false;
        }
        if (!this.isValidIdWithWildCards(id)) {
            addViolation(problems, severity, version, prefix + fieldName, sourceHint, "with value '" + id + "' does not match a valid id pattern.", tracker);
            return false;
        }
        return true;
    }
    
    private boolean isValidIdWithWildCards(final String id) {
        for (int i = 0; i < id.length(); ++i) {
            final char c = id.charAt(i);
            if (!this.isValidIdWithWildCardCharacter(c)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean isValidIdWithWildCardCharacter(final char c) {
        return this.isValidIdCharacter(c) || c == '?' || c == '*';
    }
    
    private boolean validateStringNoExpression(final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final InputLocationTracker tracker) {
        if (!this.hasExpression(string)) {
            return true;
        }
        addViolation(problems, severity, version, fieldName, null, "contains an expression but should be a constant.", tracker);
        return false;
    }
    
    private boolean validateVersionNoExpression(final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final InputLocationTracker tracker) {
        if (!this.hasExpression(string)) {
            return true;
        }
        final Matcher m = DefaultModelValidator.CI_FRIENDLY_EXPRESSION.matcher(string.trim());
        while (m.find()) {
            final String property = m.group(1);
            if (!this.versionProcessor.isValidProperty(property)) {
                addViolation(problems, severity, version, fieldName, null, "contains an expression but should be a constant.", tracker);
                return false;
            }
        }
        return true;
    }
    
    private boolean hasExpression(final String value) {
        return value != null && value.contains("${");
    }
    
    private boolean hasProjectExpression(final String value) {
        return value != null && value.contains("${project.");
    }
    
    private boolean validateStringNotEmpty(final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final InputLocationTracker tracker) {
        return this.validateStringNotEmpty("", fieldName, problems, severity, version, string, null, tracker);
    }
    
    private boolean validateStringNotEmpty(final String prefix, final String prefix2, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker) {
        if (!this.validateNotNull(prefix, prefix2, fieldName, problems, severity, version, string, sourceHint, tracker)) {
            return false;
        }
        if (!string.isEmpty()) {
            return true;
        }
        addViolation(problems, severity, version, prefix + prefix2 + fieldName, sourceHint, "is missing.", tracker);
        return false;
    }
    
    private boolean validateStringNotEmpty(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker) {
        if (!this.validateNotNull(prefix, fieldName, problems, severity, version, string, sourceHint, tracker)) {
            return false;
        }
        if (string.length() > 0) {
            return true;
        }
        addViolation(problems, severity, version, prefix + fieldName, sourceHint, "is missing.", tracker);
        return false;
    }
    
    private boolean validateNotNull(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final Object object, final String sourceHint, final InputLocationTracker tracker) {
        if (object != null) {
            return true;
        }
        addViolation(problems, severity, version, prefix + fieldName, sourceHint, "is missing.", tracker);
        return false;
    }
    
    private boolean validateNotNull(final String prefix, final String prefix2, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final Object object, final String sourceHint, final InputLocationTracker tracker) {
        if (object != null) {
            return true;
        }
        addViolation(problems, severity, version, prefix + prefix2 + fieldName, sourceHint, "is missing.", tracker);
        return false;
    }
    
    private boolean validateBoolean(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker) {
        if (string == null || string.length() <= 0) {
            return true;
        }
        if ("true".equalsIgnoreCase(string) || "false".equalsIgnoreCase(string)) {
            return true;
        }
        addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be 'true' or 'false' but is '" + string + "'.", tracker);
        return false;
    }
    
    private boolean validateEnum(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker, final String... validValues) {
        if (string == null || string.length() <= 0) {
            return true;
        }
        final List<String> values = Arrays.asList(validValues);
        if (values.contains(string)) {
            return true;
        }
        addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be one of " + values + " but is '" + string + "'.", tracker);
        return false;
    }
    
    private boolean validateModelVersion(final ModelProblemCollector problems, final String string, final InputLocationTracker tracker, final String... validVersions) {
        if (string == null || string.length() <= 0) {
            return true;
        }
        final List<String> values = Arrays.asList(validVersions);
        if (values.contains(string)) {
            return true;
        }
        boolean newerThanAll = true;
        boolean olderThanAll = true;
        for (final String validValue : validVersions) {
            final int comparison = compareModelVersions(validValue, string);
            newerThanAll = (newerThanAll && comparison < 0);
            olderThanAll = (olderThanAll && comparison > 0);
        }
        if (newerThanAll) {
            addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, "modelVersion", null, "of '" + string + "' is newer than the versions supported by this version of Maven: " + values + ". Building this project requires a newer version of Maven.", tracker);
        }
        else if (olderThanAll) {
            addViolation(problems, ModelProblem.Severity.FATAL, ModelProblem.Version.V20, "modelVersion", null, "of '" + string + "' is older than the versions supported by this version of Maven: " + values + ". Building this project requires an older version of Maven.", tracker);
        }
        else {
            addViolation(problems, ModelProblem.Severity.ERROR, ModelProblem.Version.V20, "modelVersion", null, "must be one of " + values + " but is '" + string + "'.", tracker);
        }
        return false;
    }
    
    private static int compareModelVersions(final String first, final String second) {
        final String[] firstSegments = StringUtils.split(first, ".");
        final String[] secondSegments = StringUtils.split(second, ".");
        for (int i = 0; i < Math.max(firstSegments.length, secondSegments.length); ++i) {
            final int result = Long.valueOf((i < firstSegments.length) ? firstSegments[i] : "0").compareTo(Long.valueOf((i < secondSegments.length) ? secondSegments[i] : "0"));
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }
    
    private boolean validateBannedCharacters(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker, final String banned) {
        if (string != null) {
            for (int i = string.length() - 1; i >= 0; --i) {
                if (banned.indexOf(string.charAt(i)) >= 0) {
                    addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must not contain any of these characters " + banned + " but found " + string.charAt(i), tracker);
                    return false;
                }
            }
        }
        return true;
    }
    
    private boolean validateVersion(final String prefix, final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker) {
        if (string == null || string.length() <= 0) {
            return true;
        }
        if (this.hasExpression(string)) {
            addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be a valid version but is '" + string + "'.", tracker);
            return false;
        }
        return this.validateBannedCharacters(prefix, fieldName, problems, severity, version, string, sourceHint, tracker, "\\/:\"<>|?*");
    }
    
    private boolean validate20ProperSnapshotVersion(final String fieldName, final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String string, final String sourceHint, final InputLocationTracker tracker) {
        if (string == null || string.length() <= 0) {
            return true;
        }
        if (string.endsWith("SNAPSHOT") && !string.endsWith("-SNAPSHOT")) {
            addViolation(problems, severity, version, fieldName, sourceHint, "uses an unsupported snapshot version format, should be '*-SNAPSHOT' instead.", tracker);
            return false;
        }
        return true;
    }
    
    private boolean validate20PluginVersion(final String fieldName, final ModelProblemCollector problems, final String string, final String sourceHint, final InputLocationTracker tracker, final ModelBuildingRequest request) {
        if (string == null) {
            return true;
        }
        final ModelProblem.Severity errOn30 = getSeverity(request, 30);
        if (!this.validateVersion("", fieldName, problems, errOn30, ModelProblem.Version.V20, string, sourceHint, tracker)) {
            return false;
        }
        if (string.length() <= 0 || "RELEASE".equals(string) || "LATEST".equals(string)) {
            addViolation(problems, errOn30, ModelProblem.Version.V20, fieldName, sourceHint, "must be a valid version but is '" + string + "'.", tracker);
            return false;
        }
        return true;
    }
    
    private static void addViolation(final ModelProblemCollector problems, final ModelProblem.Severity severity, final ModelProblem.Version version, final String fieldName, final String sourceHint, final String message, final InputLocationTracker tracker) {
        final StringBuilder buffer = new StringBuilder(256);
        buffer.append('\'').append(fieldName).append('\'');
        if (sourceHint != null) {
            buffer.append(" for ").append(sourceHint);
        }
        buffer.append(' ').append(message);
        problems.add(new ModelProblemCollectorRequest(severity, version).setMessage(buffer.toString()).setLocation(getLocation(fieldName, tracker)));
    }
    
    private static InputLocation getLocation(String fieldName, final InputLocationTracker tracker) {
        InputLocation location = null;
        if (tracker != null) {
            if (fieldName != null) {
                Object key = fieldName;
                final int idx = fieldName.lastIndexOf(46);
                if (idx >= 0) {
                    fieldName = (String)(key = fieldName.substring(idx + 1));
                }
                if (fieldName.endsWith("]")) {
                    key = fieldName.substring(fieldName.lastIndexOf(91) + 1, fieldName.length() - 1);
                    try {
                        key = Integer.valueOf(key.toString());
                    }
                    catch (final NumberFormatException ex) {}
                }
                location = tracker.getLocation(key);
            }
            if (location == null) {
                location = tracker.getLocation("");
            }
        }
        return location;
    }
    
    private static boolean equals(final String s1, final String s2) {
        return StringUtils.clean(s1).equals(StringUtils.clean(s2));
    }
    
    private static ModelProblem.Severity getSeverity(final ModelBuildingRequest request, final int errorThreshold) {
        return getSeverity(request.getValidationLevel(), errorThreshold);
    }
    
    private static ModelProblem.Severity getSeverity(final int validationLevel, final int errorThreshold) {
        if (validationLevel < errorThreshold) {
            return ModelProblem.Severity.WARNING;
        }
        return ModelProblem.Severity.ERROR;
    }
    
    static {
        CI_FRIENDLY_EXPRESSION = Pattern.compile("\\$\\{(.+?)}");
        EXPRESSION_PROJECT_NAME_PATTERN = Pattern.compile("\\$\\{(project.+?)}");
    }
}
