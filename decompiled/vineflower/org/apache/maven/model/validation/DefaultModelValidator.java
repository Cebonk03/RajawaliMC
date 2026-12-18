package org.apache.maven.model.validation;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.Activation;
import org.apache.maven.model.ActivationFile;
import org.apache.maven.model.Build;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Exclusion;
import org.apache.maven.model.InputLocation;
import org.apache.maven.model.InputLocationTracker;
import org.apache.maven.model.Model;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Profile;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.Repository;
import org.apache.maven.model.Resource;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem.Severity;
import org.apache.maven.model.building.ModelProblem.Version;
import org.apache.maven.model.interpolation.ModelVersionProcessor;
import org.codehaus.plexus.util.StringUtils;

@Named
@Singleton
public class DefaultModelValidator implements ModelValidator {
   private static final Pattern CI_FRIENDLY_EXPRESSION = Pattern.compile("\\$\\{(.+?)}");
   private static final Pattern EXPRESSION_PROJECT_NAME_PATTERN = Pattern.compile("\\$\\{(project.+?)}");
   private static final String ILLEGAL_FS_CHARS = "\\/:\"<>|?*";
   private static final String ILLEGAL_VERSION_CHARS = "\\/:\"<>|?*";
   private static final String ILLEGAL_REPO_ID_CHARS = "\\/:\"<>|?*";
   private static final String EMPTY = "";
   private final Set<String> validIds = new HashSet<>();
   private ModelVersionProcessor versionProcessor;

   @Inject
   public DefaultModelValidator(ModelVersionProcessor versionProcessor) {
      this.versionProcessor = versionProcessor;
   }

   @Override
   public void validateRawModel(Model m, ModelBuildingRequest request, ModelProblemCollector problems) {
      Parent parent = m.getParent();
      if (parent != null) {
         this.validateStringNotEmpty("parent.groupId", problems, Severity.FATAL, Version.BASE, parent.getGroupId(), parent);
         this.validateStringNotEmpty("parent.artifactId", problems, Severity.FATAL, Version.BASE, parent.getArtifactId(), parent);
         this.validateStringNotEmpty("parent.version", problems, Severity.FATAL, Version.BASE, parent.getVersion(), parent);
         if (equals(parent.getGroupId(), m.getGroupId()) && equals(parent.getArtifactId(), m.getArtifactId())) {
            addViolation(
               problems,
               Severity.FATAL,
               Version.BASE,
               "parent.artifactId",
               null,
               "must be changed, the parent element cannot have the same groupId:artifactId as the project.",
               parent
            );
         }

         if (equals("LATEST", parent.getVersion()) || equals("RELEASE", parent.getVersion())) {
            addViolation(
               problems, Severity.WARNING, Version.BASE, "parent.version", null, "is either LATEST or RELEASE (both of them are being deprecated)", parent
            );
         }
      }

      if (request.getValidationLevel() >= 20) {
         Severity errOn30 = getSeverity(request, 30);
         this.validateStringNotEmpty("modelVersion", problems, Severity.ERROR, Version.V20, m.getModelVersion(), m);
         this.validateModelVersion(problems, m.getModelVersion(), m, "4.0.0");
         this.validateStringNoExpression("groupId", problems, Severity.WARNING, Version.V20, m.getGroupId(), m);
         if (parent == null) {
            this.validateStringNotEmpty("groupId", problems, Severity.FATAL, Version.V20, m.getGroupId(), m);
         }

         this.validateStringNoExpression("artifactId", problems, Severity.WARNING, Version.V20, m.getArtifactId(), m);
         this.validateStringNotEmpty("artifactId", problems, Severity.FATAL, Version.V20, m.getArtifactId(), m);
         this.validateVersionNoExpression("version", problems, Severity.WARNING, Version.V20, m.getVersion(), m);
         if (parent == null) {
            this.validateStringNotEmpty("version", problems, Severity.FATAL, Version.V20, m.getVersion(), m);
         }

         this.validate20RawDependencies(problems, m.getDependencies(), "dependencies.dependency.", "", request);
         this.validate20RawDependenciesSelfReferencing(problems, m, m.getDependencies(), "dependencies.dependency", request);
         if (m.getDependencyManagement() != null) {
            this.validate20RawDependencies(
               problems, m.getDependencyManagement().getDependencies(), "dependencyManagement.dependencies.dependency.", "", request
            );
         }

         this.validateRawRepositories(problems, m.getRepositories(), "repositories.repository.", "", request);
         this.validateRawRepositories(problems, m.getPluginRepositories(), "pluginRepositories.pluginRepository.", "", request);
         Build build = m.getBuild();
         if (build != null) {
            this.validate20RawPlugins(problems, build.getPlugins(), "build.plugins.plugin.", "", request);
            PluginManagement mgmt = build.getPluginManagement();
            if (mgmt != null) {
               this.validate20RawPlugins(problems, mgmt.getPlugins(), "build.pluginManagement.plugins.plugin.", "", request);
            }
         }

         Set<String> profileIds = new HashSet<>();

         for (Profile profile : m.getProfiles()) {
            String prefix = "profiles.profile[" + profile.getId() + "].";
            if (!profileIds.add(profile.getId())) {
               addViolation(
                  problems, errOn30, Version.V20, "profiles.profile.id", null, "must be unique but found duplicate profile with id " + profile.getId(), profile
               );
            }

            this.validate30RawProfileActivation(problems, profile.getActivation(), prefix);
            this.validate20RawDependencies(problems, profile.getDependencies(), prefix, "dependencies.dependency.", request);
            if (profile.getDependencyManagement() != null) {
               this.validate20RawDependencies(
                  problems, profile.getDependencyManagement().getDependencies(), prefix, "dependencyManagement.dependencies.dependency.", request
               );
            }

            this.validateRawRepositories(problems, profile.getRepositories(), prefix, "repositories.repository.", request);
            this.validateRawRepositories(problems, profile.getPluginRepositories(), prefix, "pluginRepositories.pluginRepository.", request);
            BuildBase buildBase = profile.getBuild();
            if (buildBase != null) {
               this.validate20RawPlugins(problems, buildBase.getPlugins(), prefix, "plugins.plugin.", request);
               PluginManagement mgmt = buildBase.getPluginManagement();
               if (mgmt != null) {
                  this.validate20RawPlugins(problems, mgmt.getPlugins(), prefix, "pluginManagement.plugins.plugin.", request);
               }
            }
         }
      }
   }

   private void validate30RawProfileActivation(ModelProblemCollector problems, Activation activation, String prefix) {
      if (activation != null && activation.getFile() != null) {
         ActivationFile file = activation.getFile();
         String path;
         String location;
         if (file.getExists() != null && !file.getExists().isEmpty()) {
            path = file.getExists();
            location = "exists";
         } else {
            if (file.getMissing() == null || file.getMissing().isEmpty()) {
               return;
            }

            path = file.getMissing();
            location = "missing";
         }

         if (this.hasProjectExpression(path)) {
            Matcher matcher = EXPRESSION_PROJECT_NAME_PATTERN.matcher(path);

            while (matcher.find()) {
               String propertyName = matcher.group(0);
               if (!"${project.basedir}".equals(propertyName)) {
                  addViolation(
                     problems,
                     Severity.WARNING,
                     Version.V30,
                     prefix + "activation.file." + location,
                     null,
                     "Failed to interpolate file location " + path + ": " + propertyName + " expressions are not supported during profile activation.",
                     file.getLocation(location)
                  );
               }
            }
         }
      }
   }

   private void validate20RawPlugins(ModelProblemCollector problems, List<Plugin> plugins, String prefix, String prefix2, ModelBuildingRequest request) {
      Severity errOn31 = getSeverity(request, 31);
      Map<String, Plugin> index = new HashMap<>();

      for (Plugin plugin : plugins) {
         if (plugin.getGroupId() == null || plugin.getGroupId() != null && plugin.getGroupId().trim().isEmpty()) {
            addViolation(
               problems, Severity.FATAL, Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "groupId of a plugin must be defined. ", plugin
            );
         }

         if (plugin.getArtifactId() == null || plugin.getArtifactId() != null && plugin.getArtifactId().trim().isEmpty()) {
            addViolation(
               problems, Severity.FATAL, Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "artifactId of a plugin must be defined. ", plugin
            );
         }

         if (plugin.getVersion() != null && plugin.getVersion().trim().isEmpty()) {
            addViolation(
               problems, Severity.FATAL, Version.V20, prefix + prefix2 + "(groupId:artifactId)", null, "version of a plugin must be defined. ", plugin
            );
         }

         String key = plugin.getKey();
         Plugin existing = index.get(key);
         if (existing != null) {
            addViolation(
               problems,
               errOn31,
               Version.V20,
               prefix + prefix2 + "(groupId:artifactId)",
               null,
               "must be unique but found duplicate declaration of plugin " + key,
               plugin
            );
         } else {
            index.put(key, plugin);
         }

         Set<String> executionIds = new HashSet<>();

         for (PluginExecution exec : plugin.getExecutions()) {
            if (!executionIds.add(exec.getId())) {
               addViolation(
                  problems,
                  Severity.ERROR,
                  Version.V20,
                  prefix + prefix2 + "[" + plugin.getKey() + "].executions.execution.id",
                  null,
                  "must be unique but found duplicate execution with id " + exec.getId(),
                  exec
               );
            }
         }
      }
   }

   @Override
   public void validateEffectiveModel(Model m, ModelBuildingRequest request, ModelProblemCollector problems) {
      this.validateStringNotEmpty("modelVersion", problems, Severity.ERROR, Version.BASE, m.getModelVersion(), m);
      this.validateId("groupId", problems, m.getGroupId(), m);
      this.validateId("artifactId", problems, m.getArtifactId(), m);
      this.validateStringNotEmpty("packaging", problems, Severity.ERROR, Version.BASE, m.getPackaging(), m);
      if (!m.getModules().isEmpty()) {
         if (!"pom".equals(m.getPackaging())) {
            addViolation(
               problems,
               Severity.ERROR,
               Version.BASE,
               "packaging",
               null,
               "with value '" + m.getPackaging() + "' is invalid. Aggregator projects require 'pom' as packaging.",
               m
            );
         }

         int i = 0;

         for (int n = m.getModules().size(); i < n; i++) {
            String module = m.getModules().get(i);
            if (StringUtils.isBlank(module)) {
               addViolation(
                  problems,
                  Severity.ERROR,
                  Version.BASE,
                  "modules.module[" + i + "]",
                  null,
                  "has been specified without a path to the project directory.",
                  m.getLocation("modules")
               );
            }
         }
      }

      this.validateStringNotEmpty("version", problems, Severity.ERROR, Version.BASE, m.getVersion(), m);
      Severity errOn30 = getSeverity(request, 30);
      this.validateEffectiveDependencies(problems, m, m.getDependencies(), false, request);
      DependencyManagement mgmt = m.getDependencyManagement();
      if (mgmt != null) {
         this.validateEffectiveDependencies(problems, m, mgmt.getDependencies(), true, request);
      }

      if (request.getValidationLevel() >= 20) {
         Set<String> modules = new HashSet<>();
         int i = 0;

         for (int n = m.getModules().size(); i < n; i++) {
            String module = m.getModules().get(i);
            if (!modules.add(module)) {
               addViolation(
                  problems,
                  Severity.ERROR,
                  Version.V20,
                  "modules.module[" + i + "]",
                  null,
                  "specifies duplicate child module " + module,
                  m.getLocation("modules")
               );
            }
         }

         Severity errOn31 = getSeverity(request, 31);
         this.validateBannedCharacters("", "version", problems, errOn31, Version.V20, m.getVersion(), null, m, "\\/:\"<>|?*");
         this.validate20ProperSnapshotVersion("version", problems, errOn31, Version.V20, m.getVersion(), null, m);
         Build build = m.getBuild();
         if (build != null) {
            for (Plugin p : build.getPlugins()) {
               this.validateStringNotEmpty("build.plugins.plugin.artifactId", problems, Severity.ERROR, Version.V20, p.getArtifactId(), p);
               this.validateStringNotEmpty("build.plugins.plugin.groupId", problems, Severity.ERROR, Version.V20, p.getGroupId(), p);
               this.validate20PluginVersion("build.plugins.plugin.version", problems, p.getVersion(), p.getKey(), p, request);
               this.validateBoolean("build.plugins.plugin.inherited", "", problems, errOn30, Version.V20, p.getInherited(), p.getKey(), p);
               this.validateBoolean("build.plugins.plugin.extensions", "", problems, errOn30, Version.V20, p.getExtensions(), p.getKey(), p);
               this.validate20EffectivePluginDependencies(problems, p, request);
            }

            this.validate20RawResources(problems, build.getResources(), "build.resources.resource.", request);
            this.validate20RawResources(problems, build.getTestResources(), "build.testResources.testResource.", request);
         }

         Reporting reporting = m.getReporting();
         if (reporting != null) {
            for (ReportPlugin p : reporting.getPlugins()) {
               this.validateStringNotEmpty("reporting.plugins.plugin.artifactId", problems, Severity.ERROR, Version.V20, p.getArtifactId(), p);
               this.validateStringNotEmpty("reporting.plugins.plugin.groupId", problems, Severity.ERROR, Version.V20, p.getGroupId(), p);
            }
         }

         for (Repository repository : m.getRepositories()) {
            this.validate20EffectiveRepository(problems, repository, "repositories.repository.", request);
         }

         for (Repository repository : m.getPluginRepositories()) {
            this.validate20EffectiveRepository(problems, repository, "pluginRepositories.pluginRepository.", request);
         }

         DistributionManagement distMgmt = m.getDistributionManagement();
         if (distMgmt != null) {
            if (distMgmt.getStatus() != null) {
               addViolation(problems, Severity.ERROR, Version.V20, "distributionManagement.status", null, "must not be specified.", distMgmt);
            }

            this.validate20EffectiveRepository(problems, distMgmt.getRepository(), "distributionManagement.repository.", request);
            this.validate20EffectiveRepository(problems, distMgmt.getSnapshotRepository(), "distributionManagement.snapshotRepository.", request);
         }
      }
   }

   private void validate20RawDependencies(
      ModelProblemCollector problems, List<Dependency> dependencies, String prefix, String prefix2, ModelBuildingRequest request
   ) {
      Severity errOn30 = getSeverity(request, 30);
      Severity errOn31 = getSeverity(request, 31);
      Map<String, Dependency> index = new HashMap<>();

      for (Dependency dependency : dependencies) {
         String key = dependency.getManagementKey();
         if ("import".equals(dependency.getScope())) {
            if (!"pom".equals(dependency.getType())) {
               addViolation(
                  problems, Severity.WARNING, Version.V20, prefix + prefix2 + "type", key, "must be 'pom' to import the managed dependencies.", dependency
               );
            } else if (StringUtils.isNotEmpty(dependency.getClassifier())) {
               addViolation(
                  problems, errOn30, Version.V20, prefix + prefix2 + "classifier", key, "must be empty, imported POM cannot have a classifier.", dependency
               );
            }
         } else if ("system".equals(dependency.getScope())) {
            if (request.getValidationLevel() >= 31) {
               addViolation(
                  problems, Severity.WARNING, Version.V31, prefix + prefix2 + "scope", key, "declares usage of deprecated 'system' scope ", dependency
               );
            }

            String sysPath = dependency.getSystemPath();
            if (StringUtils.isNotEmpty(sysPath)) {
               if (!this.hasExpression(sysPath)) {
                  addViolation(
                     problems,
                     Severity.WARNING,
                     Version.V20,
                     prefix + prefix2 + "systemPath",
                     key,
                     "should use a variable instead of a hard-coded path " + sysPath,
                     dependency
                  );
               } else if (sysPath.contains("${basedir}") || sysPath.contains("${project.basedir}")) {
                  addViolation(
                     problems,
                     Severity.WARNING,
                     Version.V20,
                     prefix + prefix2 + "systemPath",
                     key,
                     "should not point at files within the project directory, " + sysPath + " will be unresolvable by dependent projects",
                     dependency
                  );
               }
            }
         }

         if (equals("LATEST", dependency.getVersion()) || equals("RELEASE", dependency.getVersion())) {
            addViolation(
               problems,
               Severity.WARNING,
               Version.BASE,
               prefix + prefix2 + "version",
               key,
               "is either LATEST or RELEASE (both of them are being deprecated)",
               dependency
            );
         }

         Dependency existing = index.get(key);
         if (existing != null) {
            String msg;
            if (equals(existing.getVersion(), dependency.getVersion())) {
               msg = "duplicate declaration of version " + Objects.toString(dependency.getVersion(), "(?)");
            } else {
               msg = "version " + Objects.toString(existing.getVersion(), "(?)") + " vs " + Objects.toString(dependency.getVersion(), "(?)");
            }

            addViolation(
               problems,
               errOn31,
               Version.V20,
               prefix + prefix2 + "(groupId:artifactId:type:classifier)",
               null,
               "must be unique: " + key + " -> " + msg,
               dependency
            );
         } else {
            index.put(key, dependency);
         }
      }
   }

   private void validate20RawDependenciesSelfReferencing(
      ModelProblemCollector problems, Model m, List<Dependency> dependencies, String prefix, ModelBuildingRequest request
   ) {
      for (Dependency dependency : dependencies) {
         String key = dependency.getGroupId()
            + ":"
            + dependency.getArtifactId()
            + ":"
            + dependency.getVersion()
            + (dependency.getClassifier() != null ? ":" + dependency.getClassifier() : "");
         String mKey = m.getGroupId() + ":" + m.getArtifactId() + ":" + m.getVersion();
         if (key.equals(mKey)) {
            addViolation(problems, Severity.FATAL, Version.V31, prefix + "[" + key + "]", key, "is referencing itself.", dependency);
         }
      }
   }

   private void validateEffectiveDependencies(
      ModelProblemCollector problems, Model m, List<Dependency> dependencies, boolean management, ModelBuildingRequest request
   ) {
      Severity errOn30 = getSeverity(request, 30);
      String prefix = management ? "dependencyManagement.dependencies.dependency." : "dependencies.dependency.";

      for (Dependency d : dependencies) {
         this.validateEffectiveDependency(problems, d, management, prefix, request);
         if (request.getValidationLevel() >= 20) {
            this.validateBoolean(prefix, "optional", problems, errOn30, Version.V20, d.getOptional(), d.getManagementKey(), d);
            if (!management) {
               this.validateVersion(prefix, "version", problems, errOn30, Version.V20, d.getVersion(), d.getManagementKey(), d);
               this.validateEnum(
                  prefix,
                  "scope",
                  problems,
                  Severity.WARNING,
                  Version.V20,
                  d.getScope(),
                  d.getManagementKey(),
                  d,
                  "provided",
                  "compile",
                  "runtime",
                  "test",
                  "system"
               );
               this.validateEffectiveModelAgainstDependency(prefix, problems, m, d, request);
            } else {
               this.validateEnum(
                  prefix,
                  "scope",
                  problems,
                  Severity.WARNING,
                  Version.V20,
                  d.getScope(),
                  d.getManagementKey(),
                  d,
                  "provided",
                  "compile",
                  "runtime",
                  "test",
                  "system",
                  "import"
               );
            }
         }
      }
   }

   private void validateEffectiveModelAgainstDependency(String prefix, ModelProblemCollector problems, Model m, Dependency d, ModelBuildingRequest request) {
      String key = d.getGroupId() + ":" + d.getArtifactId() + ":" + d.getVersion() + (d.getClassifier() != null ? ":" + d.getClassifier() : "");
      String mKey = m.getGroupId() + ":" + m.getArtifactId() + ":" + m.getVersion();
      if (key.equals(mKey)) {
         addViolation(problems, Severity.FATAL, Version.V31, prefix + "[" + key + "]", key, "is referencing itself.", d);
      }
   }

   private void validate20EffectivePluginDependencies(ModelProblemCollector problems, Plugin plugin, ModelBuildingRequest request) {
      List<Dependency> dependencies = plugin.getDependencies();
      if (!dependencies.isEmpty()) {
         String prefix = "build.plugins.plugin[" + plugin.getKey() + "].dependencies.dependency.";
         Severity errOn30 = getSeverity(request, 30);

         for (Dependency d : dependencies) {
            this.validateEffectiveDependency(problems, d, false, prefix, request);
            this.validateVersion(prefix, "version", problems, errOn30, Version.BASE, d.getVersion(), d.getManagementKey(), d);
            this.validateEnum(prefix, "scope", problems, errOn30, Version.BASE, d.getScope(), d.getManagementKey(), d, "compile", "runtime", "system");
         }
      }
   }

   private void validateEffectiveDependency(ModelProblemCollector problems, Dependency d, boolean management, String prefix, ModelBuildingRequest request) {
      this.validateId(prefix, "artifactId", problems, Severity.ERROR, Version.BASE, d.getArtifactId(), d.getManagementKey(), d);
      this.validateId(prefix, "groupId", problems, Severity.ERROR, Version.BASE, d.getGroupId(), d.getManagementKey(), d);
      if (!management) {
         this.validateStringNotEmpty(prefix, "type", problems, Severity.ERROR, Version.BASE, d.getType(), d.getManagementKey(), d);
         this.validateDependencyVersion(problems, d, prefix);
      }

      if ("system".equals(d.getScope())) {
         String systemPath = d.getSystemPath();
         if (StringUtils.isEmpty(systemPath)) {
            addViolation(problems, Severity.ERROR, Version.BASE, prefix + "systemPath", d.getManagementKey(), "is missing.", d);
         } else {
            File sysFile = new File(systemPath);
            if (!sysFile.isAbsolute()) {
               addViolation(
                  problems, Severity.ERROR, Version.BASE, prefix + "systemPath", d.getManagementKey(), "must specify an absolute path but is " + systemPath, d
               );
            } else if (!sysFile.isFile()) {
               String msg = "refers to a non-existing file " + sysFile.getAbsolutePath();
               systemPath = systemPath.replace('/', File.separatorChar).replace('\\', File.separatorChar);
               String jdkHome = request.getSystemProperties().getProperty("java.home", "") + File.separator + "..";
               if (systemPath.startsWith(jdkHome)) {
                  msg = msg + ". Please verify that you run Maven using a JDK and not just a JRE.";
               }

               addViolation(problems, Severity.WARNING, Version.BASE, prefix + "systemPath", d.getManagementKey(), msg, d);
            }
         }
      } else if (StringUtils.isNotEmpty(d.getSystemPath())) {
         addViolation(
            problems,
            Severity.ERROR,
            Version.BASE,
            prefix + "systemPath",
            d.getManagementKey(),
            "must be omitted. This field may only be specified for a dependency with system scope.",
            d
         );
      }

      if (request.getValidationLevel() >= 20) {
         for (Exclusion exclusion : d.getExclusions()) {
            if (request.getValidationLevel() < 30) {
               this.validateId(
                  prefix, "exclusions.exclusion.groupId", problems, Severity.WARNING, Version.V20, exclusion.getGroupId(), d.getManagementKey(), exclusion
               );
               this.validateId(
                  prefix,
                  "exclusions.exclusion.artifactId",
                  problems,
                  Severity.WARNING,
                  Version.V20,
                  exclusion.getArtifactId(),
                  d.getManagementKey(),
                  exclusion
               );
            } else {
               this.validateIdWithWildcards(
                  prefix, "exclusions.exclusion.groupId", problems, Severity.WARNING, Version.V30, exclusion.getGroupId(), d.getManagementKey(), exclusion
               );
               this.validateIdWithWildcards(
                  prefix,
                  "exclusions.exclusion.artifactId",
                  problems,
                  Severity.WARNING,
                  Version.V30,
                  exclusion.getArtifactId(),
                  d.getManagementKey(),
                  exclusion
               );
            }
         }
      }
   }

   protected void validateDependencyVersion(ModelProblemCollector problems, Dependency d, String prefix) {
      this.validateStringNotEmpty(prefix, "version", problems, Severity.ERROR, Version.BASE, d.getVersion(), d.getManagementKey(), d);
   }

   private void validateRawRepositories(
      ModelProblemCollector problems, List<Repository> repositories, String prefix, String prefix2, ModelBuildingRequest request
   ) {
      Map<String, Repository> index = new HashMap<>();

      for (Repository repository : repositories) {
         this.validateStringNotEmpty(prefix, prefix2, "id", problems, Severity.ERROR, Version.V20, repository.getId(), null, repository);
         this.validateStringNotEmpty(
            prefix, prefix2, "[" + repository.getId() + "].url", problems, Severity.ERROR, Version.V20, repository.getUrl(), null, repository
         );
         String key = repository.getId();
         Repository existing = index.get(key);
         if (existing != null) {
            Severity errOn30 = getSeverity(request, 30);
            addViolation(
               problems,
               errOn30,
               Version.V20,
               prefix + prefix2 + "id",
               null,
               "must be unique: " + repository.getId() + " -> " + existing.getUrl() + " vs " + repository.getUrl(),
               repository
            );
         } else {
            index.put(key, repository);
         }
      }
   }

   private void validate20EffectiveRepository(ModelProblemCollector problems, Repository repository, String prefix, ModelBuildingRequest request) {
      if (repository != null) {
         Severity errOn31 = getSeverity(request, 31);
         this.validateBannedCharacters(prefix, "id", problems, errOn31, Version.V20, repository.getId(), null, repository, "\\/:\"<>|?*");
         if ("local".equals(repository.getId())) {
            addViolation(
               problems,
               errOn31,
               Version.V20,
               prefix + "id",
               null,
               "must not be 'local', this identifier is reserved for the local repository, using it for other repositories will corrupt your repository metadata.",
               repository
            );
         }

         if ("legacy".equals(repository.getLayout())) {
            addViolation(
               problems,
               Severity.WARNING,
               Version.V20,
               prefix + "layout",
               repository.getId(),
               "uses the unsupported value 'legacy', artifact resolution might fail.",
               repository
            );
         }
      }
   }

   private void validate20RawResources(ModelProblemCollector problems, List<Resource> resources, String prefix, ModelBuildingRequest request) {
      Severity errOn30 = getSeverity(request, 30);

      for (Resource resource : resources) {
         this.validateStringNotEmpty(prefix, "directory", problems, Severity.ERROR, Version.V20, resource.getDirectory(), null, resource);
         this.validateBoolean(prefix, "filtering", problems, errOn30, Version.V20, resource.getFiltering(), resource.getDirectory(), resource);
      }
   }

   private boolean validateId(String fieldName, ModelProblemCollector problems, String id, InputLocationTracker tracker) {
      return this.validateId("", fieldName, problems, Severity.ERROR, Version.BASE, id, null, tracker);
   }

   private boolean validateId(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String id,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (this.validIds.contains(id)) {
         return true;
      } else if (!this.validateStringNotEmpty(prefix, fieldName, problems, severity, version, id, sourceHint, tracker)) {
         return false;
      } else if (!this.isValidId(id)) {
         addViolation(problems, severity, version, prefix + fieldName, sourceHint, "with value '" + id + "' does not match a valid id pattern.", tracker);
         return false;
      } else {
         this.validIds.add(id);
         return true;
      }
   }

   private boolean isValidId(String id) {
      for (int i = 0; i < id.length(); i++) {
         char c = id.charAt(i);
         if (!this.isValidIdCharacter(c)) {
            return false;
         }
      }

      return true;
   }

   private boolean isValidIdCharacter(char c) {
      return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-' || c == '_' || c == '.';
   }

   private boolean validateIdWithWildcards(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String id,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (!this.validateStringNotEmpty(prefix, fieldName, problems, severity, version, id, sourceHint, tracker)) {
         return false;
      } else if (!this.isValidIdWithWildCards(id)) {
         addViolation(problems, severity, version, prefix + fieldName, sourceHint, "with value '" + id + "' does not match a valid id pattern.", tracker);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidIdWithWildCards(String id) {
      for (int i = 0; i < id.length(); i++) {
         char c = id.charAt(i);
         if (!this.isValidIdWithWildCardCharacter(c)) {
            return false;
         }
      }

      return true;
   }

   private boolean isValidIdWithWildCardCharacter(char c) {
      return this.isValidIdCharacter(c) || c == '?' || c == '*';
   }

   private boolean validateStringNoExpression(
      String fieldName, ModelProblemCollector problems, Severity severity, Version version, String string, InputLocationTracker tracker
   ) {
      if (!this.hasExpression(string)) {
         return true;
      }

      addViolation(problems, severity, version, fieldName, null, "contains an expression but should be a constant.", tracker);
      return false;
   }

   private boolean validateVersionNoExpression(
      String fieldName, ModelProblemCollector problems, Severity severity, Version version, String string, InputLocationTracker tracker
   ) {
      if (!this.hasExpression(string)) {
         return true;
      }

      Matcher m = CI_FRIENDLY_EXPRESSION.matcher(string.trim());

      while (m.find()) {
         String property = m.group(1);
         if (!this.versionProcessor.isValidProperty(property)) {
            addViolation(problems, severity, version, fieldName, null, "contains an expression but should be a constant.", tracker);
            return false;
         }
      }

      return true;
   }

   private boolean hasExpression(String value) {
      return value != null && value.contains("${");
   }

   private boolean hasProjectExpression(String value) {
      return value != null && value.contains("${project.");
   }

   private boolean validateStringNotEmpty(
      String fieldName, ModelProblemCollector problems, Severity severity, Version version, String string, InputLocationTracker tracker
   ) {
      return this.validateStringNotEmpty("", fieldName, problems, severity, version, string, null, tracker);
   }

   private boolean validateStringNotEmpty(
      String prefix,
      String prefix2,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (!this.validateNotNull(prefix, prefix2, fieldName, problems, severity, version, string, sourceHint, tracker)) {
         return false;
      }

      if (!string.isEmpty()) {
         return true;
      }

      addViolation(problems, severity, version, prefix + prefix2 + fieldName, sourceHint, "is missing.", tracker);
      return false;
   }

   private boolean validateStringNotEmpty(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (!this.validateNotNull(prefix, fieldName, problems, severity, version, string, sourceHint, tracker)) {
         return false;
      }

      if (string.length() > 0) {
         return true;
      }

      addViolation(problems, severity, version, prefix + fieldName, sourceHint, "is missing.", tracker);
      return false;
   }

   private boolean validateNotNull(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      Object object,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (object != null) {
         return true;
      }

      addViolation(problems, severity, version, prefix + fieldName, sourceHint, "is missing.", tracker);
      return false;
   }

   private boolean validateNotNull(
      String prefix,
      String prefix2,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      Object object,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (object != null) {
         return true;
      }

      addViolation(problems, severity, version, prefix + prefix2 + fieldName, sourceHint, "is missing.", tracker);
      return false;
   }

   private boolean validateBoolean(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (string == null || string.length() <= 0) {
         return true;
      } else if (!"true".equalsIgnoreCase(string) && !"false".equalsIgnoreCase(string)) {
         addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be 'true' or 'false' but is '" + string + "'.", tracker);
         return false;
      } else {
         return true;
      }
   }

   private boolean validateEnum(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker,
      String... validValues
   ) {
      if (string != null && string.length() > 0) {
         List<String> values = Arrays.asList(validValues);
         if (values.contains(string)) {
            return true;
         }

         addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be one of " + values + " but is '" + string + "'.", tracker);
         return false;
      } else {
         return true;
      }
   }

   private boolean validateModelVersion(ModelProblemCollector problems, String string, InputLocationTracker tracker, String... validVersions) {
      if (string != null && string.length() > 0) {
         List<String> values = Arrays.asList(validVersions);
         if (values.contains(string)) {
            return true;
         }

         boolean newerThanAll = true;
         boolean olderThanAll = true;

         for (String validValue : validVersions) {
            int comparison = compareModelVersions(validValue, string);
            newerThanAll = newerThanAll && comparison < 0;
            olderThanAll = olderThanAll && comparison > 0;
         }

         if (newerThanAll) {
            addViolation(
               problems,
               Severity.FATAL,
               Version.V20,
               "modelVersion",
               null,
               "of '"
                  + string
                  + "' is newer than the versions supported by this version of Maven: "
                  + values
                  + ". Building this project requires a newer version of Maven.",
               tracker
            );
         } else if (olderThanAll) {
            addViolation(
               problems,
               Severity.FATAL,
               Version.V20,
               "modelVersion",
               null,
               "of '"
                  + string
                  + "' is older than the versions supported by this version of Maven: "
                  + values
                  + ". Building this project requires an older version of Maven.",
               tracker
            );
         } else {
            addViolation(problems, Severity.ERROR, Version.V20, "modelVersion", null, "must be one of " + values + " but is '" + string + "'.", tracker);
         }

         return false;
      } else {
         return true;
      }
   }

   private static int compareModelVersions(String first, String second) {
      String[] firstSegments = StringUtils.split(first, ".");
      String[] secondSegments = StringUtils.split(second, ".");

      for (int i = 0; i < Math.max(firstSegments.length, secondSegments.length); i++) {
         int result = Long.valueOf(i < firstSegments.length ? firstSegments[i] : "0")
            .compareTo(Long.valueOf(i < secondSegments.length ? secondSegments[i] : "0"));
         if (result != 0) {
            return result;
         }
      }

      return 0;
   }

   private boolean validateBannedCharacters(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker,
      String banned
   ) {
      if (string != null) {
         for (int i = string.length() - 1; i >= 0; i--) {
            if (banned.indexOf(string.charAt(i)) >= 0) {
               addViolation(
                  problems,
                  severity,
                  version,
                  prefix + fieldName,
                  sourceHint,
                  "must not contain any of these characters " + banned + " but found " + string.charAt(i),
                  tracker
               );
               return false;
            }
         }
      }

      return true;
   }

   private boolean validateVersion(
      String prefix,
      String fieldName,
      ModelProblemCollector problems,
      Severity severity,
      Version version,
      String string,
      String sourceHint,
      InputLocationTracker tracker
   ) {
      if (string == null || string.length() <= 0) {
         return true;
      } else if (this.hasExpression(string)) {
         addViolation(problems, severity, version, prefix + fieldName, sourceHint, "must be a valid version but is '" + string + "'.", tracker);
         return false;
      } else {
         return this.validateBannedCharacters(prefix, fieldName, problems, severity, version, string, sourceHint, tracker, "\\/:\"<>|?*");
      }
   }

   private boolean validate20ProperSnapshotVersion(
      String fieldName, ModelProblemCollector problems, Severity severity, Version version, String string, String sourceHint, InputLocationTracker tracker
   ) {
      if (string == null || string.length() <= 0) {
         return true;
      } else if (string.endsWith("SNAPSHOT") && !string.endsWith("-SNAPSHOT")) {
         addViolation(
            problems, severity, version, fieldName, sourceHint, "uses an unsupported snapshot version format, should be '*-SNAPSHOT' instead.", tracker
         );
         return false;
      } else {
         return true;
      }
   }

   private boolean validate20PluginVersion(
      String fieldName, ModelProblemCollector problems, String string, String sourceHint, InputLocationTracker tracker, ModelBuildingRequest request
   ) {
      if (string == null) {
         return true;
      }

      Severity errOn30 = getSeverity(request, 30);
      if (!this.validateVersion("", fieldName, problems, errOn30, Version.V20, string, sourceHint, tracker)) {
         return false;
      }

      if (string.length() > 0 && !"RELEASE".equals(string) && !"LATEST".equals(string)) {
         return true;
      }

      addViolation(problems, errOn30, Version.V20, fieldName, sourceHint, "must be a valid version but is '" + string + "'.", tracker);
      return false;
   }

   private static void addViolation(
      ModelProblemCollector problems, Severity severity, Version version, String fieldName, String sourceHint, String message, InputLocationTracker tracker
   ) {
      StringBuilder buffer = new StringBuilder(256);
      buffer.append('\'').append(fieldName).append('\'');
      if (sourceHint != null) {
         buffer.append(" for ").append(sourceHint);
      }

      buffer.append(' ').append(message);
      problems.add(new ModelProblemCollectorRequest(severity, version).setMessage(buffer.toString()).setLocation(getLocation(fieldName, tracker)));
   }

   private static InputLocation getLocation(String fieldName, InputLocationTracker tracker) {
      InputLocation location = null;
      if (tracker != null) {
         if (fieldName != null) {
            Object key = fieldName;
            int idx = fieldName.lastIndexOf(46);
            if (idx >= 0) {
               fieldName = fieldName.substring(idx + 1);
               key = fieldName;
            }

            if (fieldName.endsWith("]")) {
               key = fieldName.substring(fieldName.lastIndexOf(91) + 1, fieldName.length() - 1);

               try {
                  key = Integer.valueOf(key.toString());
               } catch (NumberFormatException var6) {
               }
            }

            location = tracker.getLocation(key);
         }

         if (location == null) {
            location = tracker.getLocation("");
         }
      }

      return location;
   }

   private static boolean equals(String s1, String s2) {
      return StringUtils.clean(s1).equals(StringUtils.clean(s2));
   }

   private static Severity getSeverity(ModelBuildingRequest request, int errorThreshold) {
      return getSeverity(request.getValidationLevel(), errorThreshold);
   }

   private static Severity getSeverity(int validationLevel, int errorThreshold) {
      return validationLevel < errorThreshold ? Severity.WARNING : Severity.ERROR;
   }
}
