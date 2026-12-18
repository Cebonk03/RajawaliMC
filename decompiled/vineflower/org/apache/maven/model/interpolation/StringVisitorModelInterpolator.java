package org.apache.maven.model.interpolation;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.Activation;
import org.apache.maven.model.ActivationFile;
import org.apache.maven.model.ActivationOS;
import org.apache.maven.model.ActivationProperty;
import org.apache.maven.model.Build;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.CiManagement;
import org.apache.maven.model.Contributor;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Developer;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Exclusion;
import org.apache.maven.model.Extension;
import org.apache.maven.model.IssueManagement;
import org.apache.maven.model.License;
import org.apache.maven.model.MailingList;
import org.apache.maven.model.Model;
import org.apache.maven.model.ModelBase;
import org.apache.maven.model.Notifier;
import org.apache.maven.model.Organization;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Prerequisites;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Relocation;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.ReportSet;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.Repository;
import org.apache.maven.model.RepositoryBase;
import org.apache.maven.model.RepositoryPolicy;
import org.apache.maven.model.Resource;
import org.apache.maven.model.Scm;
import org.apache.maven.model.Site;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem.Severity;
import org.apache.maven.model.building.ModelProblem.Version;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.codehaus.plexus.interpolation.InterpolationPostProcessor;
import org.codehaus.plexus.interpolation.RecursionInterceptor;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import org.codehaus.plexus.interpolation.ValueSource;
import org.codehaus.plexus.util.xml.Xpp3Dom;

@Named
@Singleton
public class StringVisitorModelInterpolator extends AbstractStringBasedModelInterpolator {
   @Override
   public Model interpolateModel(Model model, File projectDir, ModelBuildingRequest config, ModelProblemCollector problems) {
      List<? extends ValueSource> valueSources = this.createValueSources(model, projectDir, config, problems);
      List<? extends InterpolationPostProcessor> postProcessors = this.createPostProcessors(model, projectDir, config);
      StringVisitorModelInterpolator.InnerInterpolator innerInterpolator = this.createInterpolator(valueSources, postProcessors, problems);
      new StringVisitorModelInterpolator.ModelVisitor(innerInterpolator).visit(model);
      return model;
   }

   private StringVisitorModelInterpolator.InnerInterpolator createInterpolator(
      List<? extends ValueSource> valueSources, List<? extends InterpolationPostProcessor> postProcessors, final ModelProblemCollector problems
   ) {
      final Map<String, String> cache = new HashMap<>();
      final StringSearchInterpolator interpolator = new StringSearchInterpolator();
      interpolator.setCacheAnswers(true);

      for (ValueSource vs : valueSources) {
         interpolator.addValueSource(vs);
      }

      for (InterpolationPostProcessor postProcessor : postProcessors) {
         interpolator.addPostProcessor(postProcessor);
      }

      final RecursionInterceptor recursionInterceptor = this.createRecursionInterceptor();
      return new StringVisitorModelInterpolator.InnerInterpolator() {
         @Override
         public String interpolate(String value) {
            if (value != null && value.contains("${")) {
               String c = cache.get(value);
               if (c == null) {
                  try {
                     c = interpolator.interpolate(value, recursionInterceptor);
                  } catch (InterpolationException e) {
                     problems.add(new ModelProblemCollectorRequest(Severity.ERROR, Version.BASE).setMessage(e.getMessage()).setException(e));
                  }

                  cache.put(value, c);
               }

               return c;
            } else {
               return value;
            }
         }
      };
   }

   interface InnerInterpolator {
      String interpolate(String var1);
   }

   private static final class ModelVisitor {
      private final StringVisitorModelInterpolator.InnerInterpolator interpolator;

      ModelVisitor(StringVisitorModelInterpolator.InnerInterpolator interpolator) {
         this.interpolator = interpolator;
      }

      void visit(Model model) {
         if (model != null) {
            this.visit((ModelBase)model);
            String orgModelVersion = model.getModelVersion();
            String intModelVersion = this.interpolate(orgModelVersion);
            if (orgModelVersion != intModelVersion) {
               model.setModelVersion(intModelVersion);
            }

            this.visit(model.getParent());
            String orgGroupId = model.getGroupId();
            String intGroupId = this.interpolate(orgGroupId);
            if (orgGroupId != intGroupId) {
               model.setGroupId(intGroupId);
            }

            String orgArtifactId = model.getArtifactId();
            String intArtifactId = this.interpolate(orgArtifactId);
            if (orgArtifactId != intArtifactId) {
               model.setArtifactId(intArtifactId);
            }

            String orgVersion = model.getVersion();
            String intVersion = this.interpolate(orgVersion);
            if (orgVersion != intVersion) {
               model.setVersion(intVersion);
            }

            String orgPackaging = model.getPackaging();
            String intPackaging = this.interpolate(orgPackaging);
            if (orgPackaging != intPackaging) {
               model.setPackaging(intPackaging);
            }

            String orgName = model.getName();
            String intName = this.interpolate(orgName);
            if (orgName != intName) {
               model.setName(intName);
            }

            String orgDescription = model.getDescription();
            String intDescription = this.interpolate(orgDescription);
            if (orgDescription != intDescription) {
               model.setDescription(intDescription);
            }

            String orgUrl = model.getUrl();
            String intUrl = this.interpolate(orgUrl);
            if (orgUrl != intUrl) {
               model.setUrl(intUrl);
            }

            String orgChildProjectUrlInheritAppendPath = model.getChildProjectUrlInheritAppendPath();
            String intChildProjectUrlInheritAppendPath = this.interpolate(orgChildProjectUrlInheritAppendPath);
            if (orgChildProjectUrlInheritAppendPath != intChildProjectUrlInheritAppendPath) {
               model.setChildProjectUrlInheritAppendPath(intChildProjectUrlInheritAppendPath);
            }

            String orgInceptionYear = model.getInceptionYear();
            String intInceptionYear = this.interpolate(orgInceptionYear);
            if (orgInceptionYear != intInceptionYear) {
               model.setInceptionYear(intInceptionYear);
            }

            this.visit(model.getOrganization());

            for (License license : model.getLicenses()) {
               this.visit(license);
            }

            for (Developer developer : model.getDevelopers()) {
               this.visit(developer);
            }

            for (Contributor contributor : model.getContributors()) {
               this.visit(contributor);
            }

            for (MailingList mailingList : model.getMailingLists()) {
               this.visit(mailingList);
            }

            this.visit(model.getPrerequisites());
            this.visit(model.getScm());
            this.visit(model.getIssueManagement());
            this.visit(model.getCiManagement());
            this.visit(model.getBuild());

            for (Profile profile : model.getProfiles()) {
               this.visit(profile);
            }
         }
      }

      private void visit(Parent parent) {
         if (parent != null) {
            String org = parent.getGroupId();
            String val = this.interpolate(org);
            if (org != val) {
               parent.setGroupId(val);
            }

            org = parent.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               parent.setArtifactId(val);
            }

            org = parent.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               parent.setVersion(val);
            }

            org = parent.getRelativePath();
            val = this.interpolate(org);
            if (org != val) {
               parent.setRelativePath(val);
            }
         }
      }

      private void visit(Organization organization) {
         if (organization != null) {
            String org = organization.getName();
            String val = this.interpolate(org);
            if (org != val) {
               organization.setName(val);
            }

            org = organization.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               organization.setUrl(val);
            }
         }
      }

      private void visit(License license) {
         if (license != null) {
            String org = license.getName();
            String val = this.interpolate(org);
            if (org != val) {
               license.setName(val);
            }

            org = license.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               license.setUrl(val);
            }

            org = license.getDistribution();
            val = this.interpolate(org);
            if (org != val) {
               license.setDistribution(val);
            }

            org = license.getComments();
            val = this.interpolate(org);
            if (org != val) {
               license.setComments(val);
            }
         }
      }

      private void visit(Developer developer) {
         if (developer != null) {
            this.visit((Contributor)developer);
            String org = developer.getId();
            String val = this.interpolate(org);
            if (org != val) {
               developer.setId(val);
            }
         }
      }

      private void visit(Contributor contributor) {
         if (contributor != null) {
            String org = contributor.getName();
            String val = this.interpolate(org);
            if (org != val) {
               contributor.setName(val);
            }

            org = contributor.getEmail();
            val = this.interpolate(org);
            if (org != val) {
               contributor.setEmail(val);
            }

            org = contributor.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               contributor.setUrl(val);
            }

            org = contributor.getOrganization();
            val = this.interpolate(org);
            if (org != val) {
               contributor.setOrganization(val);
            }

            org = contributor.getOrganizationUrl();
            val = this.interpolate(org);
            if (org != val) {
               contributor.setOrganizationUrl(val);
            }

            this.visit(contributor.getRoles());
         }
      }

      private void visit(MailingList mailingList) {
         if (mailingList != null) {
            String org = mailingList.getName();
            String val = this.interpolate(org);
            if (org != val) {
               mailingList.setName(val);
            }

            org = mailingList.getSubscribe();
            val = this.interpolate(org);
            if (org != val) {
               mailingList.setSubscribe(val);
            }

            org = mailingList.getUnsubscribe();
            val = this.interpolate(org);
            if (org != val) {
               mailingList.setUnsubscribe(val);
            }

            org = mailingList.getPost();
            val = this.interpolate(org);
            if (org != val) {
               mailingList.setPost(val);
            }

            org = mailingList.getArchive();
            val = this.interpolate(org);
            if (org != val) {
               mailingList.setArchive(val);
            }
         }
      }

      private void visit(Prerequisites prerequisites) {
         if (prerequisites != null) {
            String org = prerequisites.getMaven();
            String val = this.interpolate(org);
            if (org != val) {
               prerequisites.setMaven(val);
            }
         }
      }

      private void visit(Scm scm) {
         if (scm != null) {
            String org = scm.getConnection();
            String val = this.interpolate(org);
            if (org != val) {
               scm.setConnection(val);
            }

            org = scm.getDeveloperConnection();
            val = this.interpolate(org);
            if (org != val) {
               scm.setDeveloperConnection(val);
            }

            org = scm.getTag();
            val = this.interpolate(org);
            if (org != val) {
               scm.setTag(val);
            }

            org = scm.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               scm.setUrl(val);
            }

            org = scm.getChildScmConnectionInheritAppendPath();
            val = this.interpolate(org);
            if (org != val) {
               scm.setChildScmConnectionInheritAppendPath(val);
            }

            org = scm.getChildScmDeveloperConnectionInheritAppendPath();
            val = this.interpolate(org);
            if (org != val) {
               scm.setChildScmDeveloperConnectionInheritAppendPath(val);
            }

            org = scm.getChildScmUrlInheritAppendPath();
            val = this.interpolate(org);
            if (org != val) {
               scm.setChildScmUrlInheritAppendPath(val);
            }
         }
      }

      private void visit(IssueManagement issueManagement) {
         if (issueManagement != null) {
            String org = issueManagement.getSystem();
            String val = this.interpolate(org);
            if (org != val) {
               issueManagement.setSystem(val);
            }

            org = issueManagement.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               issueManagement.setUrl(val);
            }
         }
      }

      private void visit(CiManagement ciManagement) {
         if (ciManagement != null) {
            String org = ciManagement.getSystem();
            String val = this.interpolate(org);
            if (org != val) {
               ciManagement.setSystem(val);
            }

            org = ciManagement.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               ciManagement.setUrl(val);
            }

            for (Notifier notifier : ciManagement.getNotifiers()) {
               this.visit(notifier);
            }
         }
      }

      private void visit(Notifier notifier) {
         if (notifier != null) {
            String org = notifier.getType();
            String val = this.interpolate(org);
            if (org != val) {
               notifier.setType(val);
            }

            this.visit(notifier.getConfiguration());
         }
      }

      private void visit(BuildBase build) {
         if (build != null) {
            for (Plugin plugin : build.getPlugins()) {
               this.visit(plugin);
            }

            this.visit(build.getPluginManagement());
            String org = build.getDefaultGoal();
            String val = this.interpolate(org);
            if (org != val) {
               build.setDefaultGoal(val);
            }

            for (Resource resource : build.getResources()) {
               this.visit(resource);
            }

            for (Resource resource : build.getTestResources()) {
               this.visit(resource);
            }

            org = build.getDirectory();
            val = this.interpolate(org);
            if (org != val) {
               build.setDirectory(val);
            }

            org = build.getFinalName();
            val = this.interpolate(org);
            if (org != val) {
               build.setFinalName(val);
            }

            this.visit(build.getFilters());
         }
      }

      private void visit(PluginManagement pluginManagement) {
         if (pluginManagement != null) {
            for (Plugin plugin : pluginManagement.getPlugins()) {
               this.visit(plugin);
            }
         }
      }

      private void visit(Build build) {
         if (build != null) {
            this.visit((BuildBase)build);
            String org = build.getSourceDirectory();
            String val = this.interpolate(org);
            if (org != val) {
               build.setSourceDirectory(val);
            }

            org = build.getScriptSourceDirectory();
            val = this.interpolate(org);
            if (org != val) {
               build.setScriptSourceDirectory(val);
            }

            org = build.getTestSourceDirectory();
            val = this.interpolate(org);
            if (org != val) {
               build.setTestSourceDirectory(val);
            }

            org = build.getOutputDirectory();
            val = this.interpolate(org);
            if (org != val) {
               build.setOutputDirectory(val);
            }

            org = build.getTestOutputDirectory();
            val = this.interpolate(org);
            if (org != val) {
               build.setTestOutputDirectory(val);
            }

            for (Extension extension : build.getExtensions()) {
               this.visit(extension);
            }
         }
      }

      private void visit(Resource resource) {
         if (resource != null) {
            this.visit(resource.getIncludes());
            this.visit(resource.getExcludes());
            String org = resource.getDirectory();
            String val = this.interpolate(org);
            if (org != val) {
               resource.setDirectory(val);
            }

            org = resource.getTargetPath();
            val = this.interpolate(org);
            if (org != val) {
               resource.setTargetPath(val);
            }

            org = resource.getFiltering();
            val = this.interpolate(org);
            if (org != val) {
               resource.setFiltering(val);
            }
         }
      }

      private void visit(Plugin plugin) {
         if (plugin != null) {
            String org = plugin.getInherited();
            String val = this.interpolate(org);
            if (org != val) {
               plugin.setInherited(val);
            }

            this.visit((Xpp3Dom)plugin.getConfiguration());
            org = plugin.getGroupId();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setGroupId(val);
            }

            org = plugin.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setArtifactId(val);
            }

            org = plugin.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setVersion(val);
            }

            org = plugin.getExtensions();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setExtensions(val);
            }

            for (PluginExecution execution : plugin.getExecutions()) {
               this.visit(execution);
            }

            for (Dependency dependency : plugin.getDependencies()) {
               this.visit(dependency);
            }
         }
      }

      private void visit(PluginExecution execution) {
         if (execution != null) {
            String org = execution.getInherited();
            String val = this.interpolate(org);
            if (org != val) {
               execution.setInherited(val);
            }

            this.visit((Xpp3Dom)execution.getConfiguration());
            org = execution.getId();
            val = this.interpolate(org);
            if (org != val) {
               execution.setId(val);
            }

            org = execution.getPhase();
            val = this.interpolate(org);
            if (org != val) {
               execution.setPhase(val);
            }

            this.visit(execution.getGoals());
         }
      }

      private void visit(Xpp3Dom dom) {
         if (dom != null) {
            String org = dom.getValue();
            String val = this.interpolate(org);
            if (org != val) {
               dom.setValue(val);
            }

            for (String attr : dom.getAttributeNames()) {
               org = dom.getAttribute(attr);
               val = this.interpolate(org);
               if (org != val) {
                  dom.setAttribute(attr, val);
               }
            }

            int i = 0;

            for (int l = dom.getChildCount(); i < l; i++) {
               this.visit(dom.getChild(i));
            }
         }
      }

      private void visit(Extension extension) {
         if (extension != null) {
            String org = extension.getGroupId();
            String val = this.interpolate(org);
            if (org != val) {
               extension.setGroupId(val);
            }

            org = extension.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               extension.setArtifactId(val);
            }

            org = extension.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               extension.setVersion(val);
            }
         }
      }

      private void visit(Profile profile) {
         if (profile != null) {
            this.visit((ModelBase)profile);
            String org = profile.getId();
            String val = this.interpolate(org);
            if (org != val) {
               profile.setId(val);
            }

            this.visit(profile.getActivation());
            this.visit(profile.getBuild());
         }
      }

      private void visit(Activation activation) {
         if (activation != null) {
            String org = activation.getJdk();
            String val = this.interpolate(org);
            if (org != val) {
               activation.setJdk(val);
            }

            this.visit(activation.getOs());
            this.visit(activation.getProperty());
            this.visit(activation.getFile());
         }
      }

      private void visit(ActivationOS activationOS) {
         if (activationOS != null) {
            String org = activationOS.getName();
            String val = this.interpolate(org);
            if (org != val) {
               activationOS.setName(val);
            }

            org = activationOS.getFamily();
            val = this.interpolate(org);
            if (org != val) {
               activationOS.setFamily(val);
            }

            org = activationOS.getArch();
            val = this.interpolate(org);
            if (org != val) {
               activationOS.setArch(val);
            }

            org = activationOS.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               activationOS.setVersion(val);
            }
         }
      }

      private void visit(ActivationProperty activationProperty) {
         if (activationProperty != null) {
            String org = activationProperty.getName();
            String val = this.interpolate(org);
            if (org != val) {
               activationProperty.setName(val);
            }

            org = activationProperty.getValue();
            val = this.interpolate(org);
            if (org != val) {
               activationProperty.setValue(val);
            }
         }
      }

      private void visit(ActivationFile activationFile) {
         if (activationFile != null) {
            String org = activationFile.getMissing();
            String val = this.interpolate(org);
            if (org != val) {
               activationFile.setMissing(val);
            }

            org = activationFile.getExists();
            val = this.interpolate(org);
            if (org != val) {
               activationFile.setExists(val);
            }
         }
      }

      private void visit(ModelBase modelBase) {
         if (modelBase != null) {
            this.visit(modelBase.getModules());
            this.visit(modelBase.getDistributionManagement());
            this.visit(modelBase.getProperties());
            this.visit(modelBase.getDependencyManagement());

            for (Dependency dependency : modelBase.getDependencies()) {
               this.visit(dependency);
            }

            for (Repository repository : modelBase.getRepositories()) {
               this.visit(repository);
            }

            for (Repository repository : modelBase.getPluginRepositories()) {
               this.visit(repository);
            }

            this.visit(modelBase.getReporting());
         }
      }

      private void visit(DistributionManagement distributionManagement) {
         if (distributionManagement != null) {
            this.visit(distributionManagement.getRepository());
            this.visit(distributionManagement.getSnapshotRepository());
            this.visit(distributionManagement.getSite());
            String org = distributionManagement.getDownloadUrl();
            String val = this.interpolate(org);
            if (org != val) {
               distributionManagement.setDownloadUrl(val);
            }

            this.visit(distributionManagement.getRelocation());
         }
      }

      private void visit(Site site) {
         if (site != null) {
            String org = site.getId();
            String val = this.interpolate(org);
            if (org != val) {
               site.setId(val);
            }

            org = site.getName();
            val = this.interpolate(org);
            if (org != val) {
               site.setName(val);
            }

            org = site.getUrl();
            val = this.interpolate(org);
            if (org != val) {
               site.setUrl(val);
            }

            org = site.getChildSiteUrlInheritAppendPath();
            val = this.interpolate(org);
            if (org != val) {
               site.setChildSiteUrlInheritAppendPath(val);
            }
         }
      }

      private void visit(Relocation relocation) {
         if (relocation != null) {
            String org = relocation.getGroupId();
            String val = this.interpolate(org);
            if (org != val) {
               relocation.setGroupId(val);
            }

            org = relocation.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               relocation.setArtifactId(val);
            }

            org = relocation.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               relocation.setVersion(val);
            }

            org = relocation.getMessage();
            val = this.interpolate(org);
            if (org != val) {
               relocation.setMessage(val);
            }
         }
      }

      private void visit(DependencyManagement dependencyManagement) {
         if (dependencyManagement != null) {
            for (Dependency dependency : dependencyManagement.getDependencies()) {
               this.visit(dependency);
            }
         }
      }

      private void visit(Repository repository) {
         if (repository != null) {
            this.visit((RepositoryBase)repository);
            this.visit(repository.getReleases());
            this.visit(repository.getSnapshots());
         }
      }

      private void visit(RepositoryBase repositoryBase) {
         if (repositoryBase != null) {
            String orgId = repositoryBase.getId();
            String intId = this.interpolate(orgId);
            if (orgId != intId) {
               repositoryBase.setId(intId);
            }

            String orgName = repositoryBase.getName();
            String intName = this.interpolate(orgName);
            if (orgName != intName) {
               repositoryBase.setName(intName);
            }

            String orgUrl = repositoryBase.getUrl();
            String intUrl = this.interpolate(orgUrl);
            if (orgUrl != intUrl) {
               repositoryBase.setUrl(intUrl);
            }

            String orgLayout = repositoryBase.getLayout();
            String intLayout = this.interpolate(orgLayout);
            if (orgLayout != intLayout) {
               repositoryBase.setLayout(intLayout);
            }
         }
      }

      private void visit(RepositoryPolicy repositoryPolicy) {
         if (repositoryPolicy != null) {
            String orgEnabled = repositoryPolicy.getEnabled();
            String intEnabled = this.interpolate(orgEnabled);
            if (orgEnabled != intEnabled) {
               repositoryPolicy.setEnabled(intEnabled);
            }

            String orgUpdatePolicy = repositoryPolicy.getUpdatePolicy();
            String intUpdatePolicy = this.interpolate(orgUpdatePolicy);
            if (orgUpdatePolicy != intUpdatePolicy) {
               repositoryPolicy.setUpdatePolicy(intUpdatePolicy);
            }

            String orgChecksumPolicy = repositoryPolicy.getChecksumPolicy();
            String intChecksumPolicy = this.interpolate(orgChecksumPolicy);
            if (orgChecksumPolicy != intChecksumPolicy) {
               repositoryPolicy.setChecksumPolicy(intChecksumPolicy);
            }
         }
      }

      private void visit(Dependency dependency) {
         if (dependency != null) {
            String org = dependency.getGroupId();
            String val = this.interpolate(org);
            if (org != val) {
               dependency.setGroupId(val);
               dependency.clearManagementKey();
            }

            org = dependency.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setArtifactId(val);
               dependency.clearManagementKey();
            }

            org = dependency.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setVersion(val);
            }

            org = dependency.getType();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setType(val);
               dependency.clearManagementKey();
            }

            org = dependency.getClassifier();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setClassifier(val);
               dependency.clearManagementKey();
            }

            org = dependency.getScope();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setScope(val);
            }

            org = dependency.getSystemPath();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setSystemPath(val);
            }

            for (Exclusion exclusion : dependency.getExclusions()) {
               this.visit(exclusion);
            }

            org = dependency.getOptional();
            val = this.interpolate(org);
            if (org != val) {
               dependency.setOptional(val);
            }
         }
      }

      private void visit(Exclusion exclusion) {
         if (exclusion != null) {
            String org = exclusion.getGroupId();
            String val = this.interpolate(org);
            if (org != val) {
               exclusion.setGroupId(val);
            }

            org = exclusion.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               exclusion.setArtifactId(val);
            }
         }
      }

      private void visit(Reporting reporting) {
         if (reporting != null) {
            String org = reporting.getExcludeDefaults();
            String val = this.interpolate(org);
            if (org != val) {
               reporting.setExcludeDefaults(val);
            }

            org = reporting.getOutputDirectory();
            val = this.interpolate(org);
            if (org != val) {
               reporting.setOutputDirectory(val);
            }

            for (ReportPlugin plugin : reporting.getPlugins()) {
               this.visit(plugin);
            }
         }
      }

      private void visit(ReportPlugin plugin) {
         if (plugin != null) {
            String org = plugin.getInherited();
            String val = this.interpolate(org);
            if (org != val) {
               plugin.setInherited(val);
            }

            this.visit((Xpp3Dom)plugin.getConfiguration());
            org = plugin.getGroupId();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setGroupId(val);
            }

            org = plugin.getArtifactId();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setArtifactId(val);
            }

            org = plugin.getVersion();
            val = this.interpolate(org);
            if (org != val) {
               plugin.setVersion(val);
            }

            for (ReportSet reportSet : plugin.getReportSets()) {
               this.visit(reportSet);
            }
         }
      }

      private void visit(ReportSet reportSet) {
         if (reportSet != null) {
            String org = reportSet.getInherited();
            String val = this.interpolate(org);
            if (org != val) {
               reportSet.setInherited(val);
            }

            this.visit((Xpp3Dom)reportSet.getConfiguration());
            org = reportSet.getId();
            val = this.interpolate(org);
            if (org != val) {
               reportSet.setId(val);
            }

            this.visit(reportSet.getReports());
         }
      }

      private void visit(Properties properties) {
         if (properties != null) {
            for (Entry<Object, Object> entry : properties.entrySet()) {
               Object v = entry.getValue();
               if (v instanceof String) {
                  String value = (String)v;
                  String inter = this.interpolate(value);
                  if (value != inter && inter != null) {
                     entry.setValue(inter);
                  }
               }
            }
         }
      }

      private void visit(List<String> list) {
         if (list != null) {
            ListIterator<String> it = list.listIterator();

            while (it.hasNext()) {
               String value = it.next();
               String inter = this.interpolate(value);
               if (value != inter) {
                  it.set(inter);
               }
            }
         }
      }

      private String interpolate(String value) {
         return this.interpolator.interpolate(value);
      }
   }
}
