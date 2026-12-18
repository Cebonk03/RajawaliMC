// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.merge;

import org.apache.maven.model.Activation;
import org.apache.maven.model.PatternSet;
import org.apache.maven.model.FileSet;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.PluginContainer;
import org.apache.maven.model.Resource;
import org.apache.maven.model.PluginConfiguration;
import org.apache.maven.model.Extension;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Notifier;
import org.apache.maven.model.ReportSet;
import org.apache.maven.model.ConfigurationContainer;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.Exclusion;
import org.apache.maven.model.RepositoryPolicy;
import org.apache.maven.model.RepositoryBase;
import org.apache.maven.model.Relocation;
import org.apache.maven.model.Site;
import org.apache.maven.model.DeploymentRepository;
import org.apache.maven.model.InputLocation;
import java.util.Properties;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Repository;
import org.apache.maven.model.Dependency;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Build;
import org.apache.maven.model.Prerequisites;
import org.apache.maven.model.CiManagement;
import org.apache.maven.model.Scm;
import org.apache.maven.model.IssueManagement;
import org.apache.maven.model.Contributor;
import org.apache.maven.model.Developer;
import org.apache.maven.model.MailingList;
import org.apache.maven.model.License;
import org.apache.maven.model.Organization;
import org.apache.maven.model.Parent;
import org.apache.maven.model.ModelBase;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map;
import org.apache.maven.model.Model;

public class ModelMerger
{
    public void merge(final Model target, final Model source, final boolean sourceDominant, final Map<?, ?> hints) {
        Objects.requireNonNull(target, "target cannot be null");
        if (source == null) {
            return;
        }
        final Map<Object, Object> context = new HashMap<Object, Object>();
        if (hints != null) {
            context.putAll(hints);
        }
        this.mergeModel(target, source, sourceDominant, context);
    }
    
    protected void mergeModel(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeModelBase(target, source, sourceDominant, context);
        this.mergeModel_ChildProjectUrlInheritAppendPath(target, source, sourceDominant, context);
        this.mergeModel_ModelVersion(target, source, sourceDominant, context);
        this.mergeModel_Parent(target, source, sourceDominant, context);
        this.mergeModel_GroupId(target, source, sourceDominant, context);
        this.mergeModel_ArtifactId(target, source, sourceDominant, context);
        this.mergeModel_Version(target, source, sourceDominant, context);
        this.mergeModel_Packaging(target, source, sourceDominant, context);
        this.mergeModel_Name(target, source, sourceDominant, context);
        this.mergeModel_Description(target, source, sourceDominant, context);
        this.mergeModel_Url(target, source, sourceDominant, context);
        this.mergeModel_InceptionYear(target, source, sourceDominant, context);
        this.mergeModel_Organization(target, source, sourceDominant, context);
        this.mergeModel_Licenses(target, source, sourceDominant, context);
        this.mergeModel_MailingLists(target, source, sourceDominant, context);
        this.mergeModel_Developers(target, source, sourceDominant, context);
        this.mergeModel_Contributors(target, source, sourceDominant, context);
        this.mergeModel_IssueManagement(target, source, sourceDominant, context);
        this.mergeModel_Scm(target, source, sourceDominant, context);
        this.mergeModel_CiManagement(target, source, sourceDominant, context);
        this.mergeModel_Prerequisites(target, source, sourceDominant, context);
        this.mergeModel_Build(target, source, sourceDominant, context);
        this.mergeModel_Profiles(target, source, sourceDominant, context);
    }
    
    protected void mergeModel_ModelVersion(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getModelVersion();
        if (src != null && (sourceDominant || target.getModelVersion() == null)) {
            target.setModelVersion(src);
            target.setLocation("modelVersion", source.getLocation("modelVersion"));
        }
    }
    
    protected void mergeModel_Parent(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Parent src = source.getParent();
        if (src != null) {
            Parent tgt = target.getParent();
            if (tgt == null) {
                tgt = new Parent();
                tgt.setRelativePath((String)null);
                target.setParent(tgt);
            }
            this.mergeParent(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_GroupId(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation("groupId", source.getLocation("groupId"));
        }
    }
    
    protected void mergeModel_ArtifactId(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation("artifactId", source.getLocation("artifactId"));
        }
    }
    
    protected void mergeModel_ChildProjectUrlInheritAppendPath(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChildProjectUrlInheritAppendPath();
        if (src != null && (sourceDominant || target.getChildProjectUrlInheritAppendPath() == null)) {
            target.setChildProjectUrlInheritAppendPath(src);
            target.setLocation("child.project.url.inherit.append.path", source.getLocation("child.project.url.inherit.append.path"));
        }
    }
    
    protected void mergeModel_Version(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation("version", source.getLocation("version"));
        }
    }
    
    protected void mergeModel_Packaging(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getPackaging();
        if (src != null && (sourceDominant || target.getPackaging() == null)) {
            target.setPackaging(src);
            target.setLocation("packaging", source.getLocation("packaging"));
        }
    }
    
    protected void mergeModel_Name(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation("name", source.getLocation("name"));
        }
    }
    
    protected void mergeModel_Description(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDescription();
        if (src != null && (sourceDominant || target.getDescription() == null)) {
            target.setDescription(src);
            target.setLocation("description", source.getLocation("description"));
        }
    }
    
    protected void mergeModel_Url(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation("url", source.getLocation("url"));
        }
    }
    
    protected void mergeModel_InceptionYear(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getInceptionYear();
        if (src != null && (sourceDominant || target.getInceptionYear() == null)) {
            target.setInceptionYear(src);
            target.setLocation("inceptionYear", source.getLocation("inceptionYear"));
        }
    }
    
    protected void mergeModel_Organization(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Organization src = source.getOrganization();
        if (src != null) {
            Organization tgt = target.getOrganization();
            if (tgt == null) {
                tgt = new Organization();
                target.setOrganization(tgt);
            }
            this.mergeOrganization(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_Licenses(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setLicenses(merge(target.getLicenses(), source.getLicenses(), sourceDominant, (KeyComputer<License>)new ModelMerger.LicenseKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModel_MailingLists(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setMailingLists(merge(target.getMailingLists(), source.getMailingLists(), sourceDominant, (KeyComputer<MailingList>)new ModelMerger.MailingListKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModel_Developers(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setDevelopers(merge(target.getDevelopers(), source.getDevelopers(), sourceDominant, (KeyComputer<Developer>)new ModelMerger.DeveloperKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModel_Contributors(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setContributors(merge(target.getContributors(), source.getContributors(), sourceDominant, (KeyComputer<Contributor>)new ModelMerger.ContributorKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModel_IssueManagement(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final IssueManagement src = source.getIssueManagement();
        if (src != null) {
            IssueManagement tgt = target.getIssueManagement();
            if (tgt == null) {
                tgt = new IssueManagement();
                target.setIssueManagement(tgt);
            }
            this.mergeIssueManagement(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_Scm(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Scm src = source.getScm();
        if (src != null) {
            Scm tgt = target.getScm();
            if (tgt == null) {
                tgt = new Scm();
                tgt.setTag((String)null);
                target.setScm(tgt);
            }
            this.mergeScm(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_CiManagement(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final CiManagement src = source.getCiManagement();
        if (src != null) {
            CiManagement tgt = target.getCiManagement();
            if (tgt == null) {
                tgt = new CiManagement();
                target.setCiManagement(tgt);
            }
            this.mergeCiManagement(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_Prerequisites(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Prerequisites src = source.getPrerequisites();
        if (src != null) {
            Prerequisites tgt = target.getPrerequisites();
            if (tgt == null) {
                tgt = new Prerequisites();
                tgt.setMaven((String)null);
                target.setPrerequisites(tgt);
            }
            this.mergePrerequisites(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_Build(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Build src = source.getBuild();
        if (src != null) {
            Build tgt = target.getBuild();
            if (tgt == null) {
                tgt = new Build();
                target.setBuild(tgt);
            }
            this.mergeBuild(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModel_Profiles(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setProfiles(merge(target.getProfiles(), source.getProfiles(), sourceDominant, (KeyComputer<Profile>)new ModelMerger.ProfileKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModelBase(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeModelBase_DistributionManagement(target, source, sourceDominant, context);
        this.mergeModelBase_Modules(target, source, sourceDominant, context);
        this.mergeModelBase_Repositories(target, source, sourceDominant, context);
        this.mergeModelBase_PluginRepositories(target, source, sourceDominant, context);
        this.mergeModelBase_Dependencies(target, source, sourceDominant, context);
        this.mergeModelBase_Reporting(target, source, sourceDominant, context);
        this.mergeModelBase_DependencyManagement(target, source, sourceDominant, context);
        this.mergeModelBase_Properties(target, source, sourceDominant, context);
    }
    
    protected void mergeModelBase_Modules(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getModules();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getModules();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setModules(merged);
        }
    }
    
    protected void mergeModelBase_Dependencies(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setDependencies(merge(target.getDependencies(), source.getDependencies(), sourceDominant, (KeyComputer<Dependency>)new ModelMerger.DependencyKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModelBase_Repositories(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setRepositories(merge(target.getRepositories(), source.getRepositories(), sourceDominant, (KeyComputer<Repository>)new ModelMerger.RepositoryKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModelBase_PluginRepositories(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setPluginRepositories(merge(target.getPluginRepositories(), source.getPluginRepositories(), sourceDominant, (KeyComputer<Repository>)new ModelMerger.RepositoryKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeModelBase_DistributionManagement(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DistributionManagement src = source.getDistributionManagement();
        if (src != null) {
            DistributionManagement tgt = target.getDistributionManagement();
            if (tgt == null) {
                tgt = new DistributionManagement();
                target.setDistributionManagement(tgt);
            }
            this.mergeDistributionManagement(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModelBase_Reporting(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Reporting src = source.getReporting();
        if (src != null) {
            Reporting tgt = target.getReporting();
            if (tgt == null) {
                tgt = new Reporting();
                target.setReporting(tgt);
            }
            this.mergeReporting(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModelBase_DependencyManagement(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DependencyManagement src = source.getDependencyManagement();
        if (src != null) {
            DependencyManagement tgt = target.getDependencyManagement();
            if (tgt == null) {
                tgt = new DependencyManagement();
                target.setDependencyManagement(tgt);
            }
            this.mergeDependencyManagement(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeModelBase_Properties(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Properties merged = new Properties();
        if (sourceDominant) {
            merged.putAll(target.getProperties());
            merged.putAll(source.getProperties());
        }
        else {
            merged.putAll(source.getProperties());
            merged.putAll(target.getProperties());
        }
        target.setProperties(merged);
        target.setLocation("properties", InputLocation.merge(target.getLocation("properties"), source.getLocation("properties"), sourceDominant));
    }
    
    protected void mergeDistributionManagement(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeDistributionManagement_Repository(target, source, sourceDominant, context);
        this.mergeDistributionManagement_SnapshotRepository(target, source, sourceDominant, context);
        this.mergeDistributionManagement_Site(target, source, sourceDominant, context);
        this.mergeDistributionManagement_Status(target, source, sourceDominant, context);
        this.mergeDistributionManagement_DownloadUrl(target, source, sourceDominant, context);
    }
    
    protected void mergeDistributionManagement_Repository(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DeploymentRepository src = source.getRepository();
        if (src != null) {
            DeploymentRepository tgt = target.getRepository();
            if (tgt == null) {
                tgt = new DeploymentRepository();
                target.setRepository(tgt);
            }
            this.mergeDeploymentRepository(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeDistributionManagement_SnapshotRepository(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DeploymentRepository src = source.getSnapshotRepository();
        if (src != null) {
            DeploymentRepository tgt = target.getSnapshotRepository();
            if (tgt == null) {
                tgt = new DeploymentRepository();
                target.setSnapshotRepository(tgt);
            }
            this.mergeDeploymentRepository(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeDistributionManagement_Site(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Site src = source.getSite();
        if (src != null) {
            Site tgt = target.getSite();
            if (tgt == null) {
                tgt = new Site();
                target.setSite(tgt);
            }
            this.mergeSite(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeDistributionManagement_Status(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getStatus();
        if (src != null && (sourceDominant || target.getStatus() == null)) {
            target.setStatus(src);
            target.setLocation((Object)"status", source.getLocation((Object)"status"));
        }
    }
    
    protected void mergeDistributionManagement_DownloadUrl(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDownloadUrl();
        if (src != null && (sourceDominant || target.getDownloadUrl() == null)) {
            target.setDownloadUrl(src);
            target.setLocation((Object)"downloadUrl", source.getLocation((Object)"downloadUrl"));
        }
    }
    
    protected void mergeRelocation(final Relocation target, final Relocation source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeRelocation_GroupId(target, source, sourceDominant, context);
        this.mergeRelocation_ArtifactId(target, source, sourceDominant, context);
        this.mergeRelocation_Version(target, source, sourceDominant, context);
        this.mergeRelocation_Message(target, source, sourceDominant, context);
    }
    
    protected void mergeRelocation_GroupId(final Relocation target, final Relocation source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation((Object)"groupId", source.getLocation((Object)"groupId"));
        }
    }
    
    protected void mergeRelocation_ArtifactId(final Relocation target, final Relocation source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation((Object)"artifactId", source.getLocation((Object)"artifactId"));
        }
    }
    
    protected void mergeRelocation_Version(final Relocation target, final Relocation source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation((Object)"version", source.getLocation((Object)"version"));
        }
    }
    
    protected void mergeRelocation_Message(final Relocation target, final Relocation source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getMessage();
        if (src != null && (sourceDominant || target.getMessage() == null)) {
            target.setMessage(src);
            target.setLocation((Object)"message", source.getLocation((Object)"message"));
        }
    }
    
    protected void mergeDeploymentRepository(final DeploymentRepository target, final DeploymentRepository source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeRepository(target, source, sourceDominant, context);
        this.mergeDeploymentRepository_UniqueVersion(target, source, sourceDominant, context);
    }
    
    protected void mergeDeploymentRepository_UniqueVersion(final DeploymentRepository target, final DeploymentRepository source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant) {
            target.setUniqueVersion(source.isUniqueVersion());
            target.setLocation("uniqueVersion", source.getLocation("uniqueVersion"));
        }
    }
    
    protected void mergeSite(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeSite_ChildSiteUrlInheritAppendPath(target, source, sourceDominant, context);
        this.mergeSite_Id(target, source, sourceDominant, context);
        this.mergeSite_Name(target, source, sourceDominant, context);
        this.mergeSite_Url(target, source, sourceDominant, context);
    }
    
    protected void mergeSite_ChildSiteUrlInheritAppendPath(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChildSiteUrlInheritAppendPath();
        if (src != null && (sourceDominant || target.getChildSiteUrlInheritAppendPath() == null)) {
            target.setChildSiteUrlInheritAppendPath(src);
            target.setLocation((Object)"child.site.url.inherit.append.path", source.getLocation((Object)"child.site.url.inherit.append.path"));
        }
    }
    
    protected void mergeSite_Id(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getId();
        if (src != null && (sourceDominant || target.getId() == null)) {
            target.setId(src);
            target.setLocation((Object)"id", source.getLocation((Object)"id"));
        }
    }
    
    protected void mergeSite_Name(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation((Object)"name", source.getLocation((Object)"name"));
        }
    }
    
    protected void mergeSite_Url(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeRepository(final Repository target, final Repository source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeRepositoryBase(target, source, sourceDominant, context);
        this.mergeRepository_Releases(target, source, sourceDominant, context);
        this.mergeRepository_Snapshots(target, source, sourceDominant, context);
    }
    
    protected void mergeRepository_Releases(final Repository target, final Repository source, final boolean sourceDominant, final Map<Object, Object> context) {
        final RepositoryPolicy src = source.getReleases();
        if (src != null) {
            RepositoryPolicy tgt = target.getReleases();
            if (tgt == null) {
                tgt = new RepositoryPolicy();
                target.setReleases(tgt);
            }
            this.mergeRepositoryPolicy(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeRepository_Snapshots(final Repository target, final Repository source, final boolean sourceDominant, final Map<Object, Object> context) {
        final RepositoryPolicy src = source.getSnapshots();
        if (src != null) {
            RepositoryPolicy tgt = target.getSnapshots();
            if (tgt == null) {
                tgt = new RepositoryPolicy();
                target.setSnapshots(tgt);
            }
            this.mergeRepositoryPolicy(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergeRepositoryBase(final RepositoryBase target, final RepositoryBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeRepositoryBase_Id(target, source, sourceDominant, context);
        this.mergeRepositoryBase_Name(target, source, sourceDominant, context);
        this.mergeRepositoryBase_Url(target, source, sourceDominant, context);
        this.mergeRepositoryBase_Layout(target, source, sourceDominant, context);
    }
    
    protected void mergeRepositoryBase_Id(final RepositoryBase target, final RepositoryBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getId();
        if (src != null && (sourceDominant || target.getId() == null)) {
            target.setId(src);
            target.setLocation("id", source.getLocation("id"));
        }
    }
    
    protected void mergeRepositoryBase_Url(final RepositoryBase target, final RepositoryBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation("url", source.getLocation("url"));
        }
    }
    
    protected void mergeRepositoryBase_Name(final RepositoryBase target, final RepositoryBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation("name", source.getLocation("name"));
        }
    }
    
    protected void mergeRepositoryBase_Layout(final RepositoryBase target, final RepositoryBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getLayout();
        if (src != null && (sourceDominant || target.getLayout() == null)) {
            target.setLayout(src);
            target.setLocation("layout", source.getLocation("layout"));
        }
    }
    
    protected void mergeRepositoryPolicy(final RepositoryPolicy target, final RepositoryPolicy source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeRepositoryPolicy_Enabled(target, source, sourceDominant, context);
        this.mergeRepositoryPolicy_UpdatePolicy(target, source, sourceDominant, context);
        this.mergeRepositoryPolicy_ChecksumPolicy(target, source, sourceDominant, context);
    }
    
    protected void mergeRepositoryPolicy_Enabled(final RepositoryPolicy target, final RepositoryPolicy source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getEnabled();
        if (src != null && (sourceDominant || target.getEnabled() == null)) {
            target.setEnabled(src);
            target.setLocation((Object)"enabled", source.getLocation((Object)"enabled"));
        }
    }
    
    protected void mergeRepositoryPolicy_UpdatePolicy(final RepositoryPolicy target, final RepositoryPolicy source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUpdatePolicy();
        if (src != null && (sourceDominant || target.getUpdatePolicy() == null)) {
            target.setUpdatePolicy(src);
            target.setLocation((Object)"updatePolicy", source.getLocation((Object)"updatePolicy"));
        }
    }
    
    protected void mergeRepositoryPolicy_ChecksumPolicy(final RepositoryPolicy target, final RepositoryPolicy source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChecksumPolicy();
        if (src != null && (sourceDominant || target.getChecksumPolicy() == null)) {
            target.setChecksumPolicy(src);
            target.setLocation((Object)"checksumPolicy", source.getLocation((Object)"checksumPolicy"));
        }
    }
    
    protected void mergeDependency(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeDependency_GroupId(target, source, sourceDominant, context);
        this.mergeDependency_ArtifactId(target, source, sourceDominant, context);
        this.mergeDependency_Version(target, source, sourceDominant, context);
        this.mergeDependency_Type(target, source, sourceDominant, context);
        this.mergeDependency_Classifier(target, source, sourceDominant, context);
        this.mergeDependency_Scope(target, source, sourceDominant, context);
        this.mergeDependency_SystemPath(target, source, sourceDominant, context);
        this.mergeDependency_Optional(target, source, sourceDominant, context);
        this.mergeDependency_Exclusions(target, source, sourceDominant, context);
    }
    
    protected void mergeDependency_GroupId(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation((Object)"groupId", source.getLocation((Object)"groupId"));
        }
    }
    
    protected void mergeDependency_ArtifactId(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation((Object)"artifactId", source.getLocation((Object)"artifactId"));
        }
    }
    
    protected void mergeDependency_Version(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation((Object)"version", source.getLocation((Object)"version"));
        }
    }
    
    protected void mergeDependency_Type(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getType();
        if (src != null && (sourceDominant || target.getType() == null)) {
            target.setType(src);
            target.setLocation((Object)"type", source.getLocation((Object)"type"));
        }
    }
    
    protected void mergeDependency_Classifier(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getClassifier();
        if (src != null && (sourceDominant || target.getClassifier() == null)) {
            target.setClassifier(src);
            target.setLocation((Object)"classifier", source.getLocation((Object)"classifier"));
        }
    }
    
    protected void mergeDependency_Scope(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getScope();
        if (src != null && (sourceDominant || target.getScope() == null)) {
            target.setScope(src);
            target.setLocation((Object)"scope", source.getLocation((Object)"scope"));
        }
    }
    
    protected void mergeDependency_SystemPath(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getSystemPath();
        if (src != null && (sourceDominant || target.getSystemPath() == null)) {
            target.setSystemPath(src);
            target.setLocation((Object)"systemPath", source.getLocation((Object)"systemPath"));
        }
    }
    
    protected void mergeDependency_Optional(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getOptional();
        if (src != null && (sourceDominant || target.getOptional() == null)) {
            target.setOptional(src);
            target.setLocation((Object)"optional", source.getLocation((Object)"optional"));
        }
    }
    
    protected void mergeDependency_Exclusions(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setExclusions((List)merge(target.getExclusions(), source.getExclusions(), sourceDominant, (KeyComputer<Object>)new ModelMerger.ExclusionKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeExclusion(final Exclusion target, final Exclusion source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeExclusion_GroupId(target, source, sourceDominant, context);
        this.mergeExclusion_ArtifactId(target, source, sourceDominant, context);
    }
    
    protected void mergeExclusion_GroupId(final Exclusion target, final Exclusion source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation((Object)"groupId", source.getLocation((Object)"groupId"));
        }
    }
    
    protected void mergeExclusion_ArtifactId(final Exclusion target, final Exclusion source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation((Object)"artifactId", source.getLocation((Object)"artifactId"));
        }
    }
    
    protected void mergeReporting(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeReporting_OutputDirectory(target, source, sourceDominant, context);
        this.mergeReporting_ExcludeDefaults(target, source, sourceDominant, context);
        this.mergeReporting_Plugins(target, source, sourceDominant, context);
    }
    
    protected void mergeReporting_OutputDirectory(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getOutputDirectory();
        if (src != null && (sourceDominant || target.getOutputDirectory() == null)) {
            target.setOutputDirectory(src);
            target.setLocation((Object)"outputDirectory", source.getLocation((Object)"outputDirectory"));
        }
    }
    
    protected void mergeReporting_ExcludeDefaults(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getExcludeDefaults();
        if (src != null && (sourceDominant || target.getExcludeDefaults() == null)) {
            target.setExcludeDefaults(src);
            target.setLocation((Object)"excludeDefaults", source.getLocation((Object)"excludeDefaults"));
        }
    }
    
    protected void mergeReporting_Plugins(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setPlugins((List)merge(target.getPlugins(), source.getPlugins(), sourceDominant, (KeyComputer<Object>)new ModelMerger.ReportPluginKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeReportPlugin(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeConfigurationContainer(target, source, sourceDominant, context);
        this.mergeReportPlugin_GroupId(target, source, sourceDominant, context);
        this.mergeReportPlugin_ArtifactId(target, source, sourceDominant, context);
        this.mergeReportPlugin_Version(target, source, sourceDominant, context);
        this.mergeReportPlugin_ReportSets(target, source, sourceDominant, context);
    }
    
    protected void mergeReportPlugin_GroupId(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation("groupId", source.getLocation("groupId"));
        }
    }
    
    protected void mergeReportPlugin_ArtifactId(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation("artifactId", source.getLocation("artifactId"));
        }
    }
    
    protected void mergeReportPlugin_Version(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation("version", source.getLocation("version"));
        }
    }
    
    protected void mergeReportPlugin_ReportSets(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setReportSets(merge(target.getReportSets(), source.getReportSets(), sourceDominant, (KeyComputer<ReportSet>)new ModelMerger.ReportSetKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeReportSet(final ReportSet target, final ReportSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeConfigurationContainer(target, source, sourceDominant, context);
        this.mergeReportSet_Id(target, source, sourceDominant, context);
        this.mergeReportSet_Reports(target, source, sourceDominant, context);
    }
    
    protected void mergeReportSet_Id(final ReportSet target, final ReportSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getId();
        if (src != null && (sourceDominant || target.getId() == null)) {
            target.setId(src);
            target.setLocation("id", source.getLocation("id"));
        }
    }
    
    protected void mergeReportSet_Reports(final ReportSet target, final ReportSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getReports();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getReports();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setReports(merged);
            final InputLocation sourceLocation = source.getLocation("reports");
            if (sourceLocation != null) {
                final InputLocation targetLocation = target.getLocation("reports");
                if (targetLocation == null) {
                    target.setLocation("reports", sourceLocation);
                }
                else {
                    for (int i = 0; i < src.size(); ++i) {
                        targetLocation.setLocation(tgt.size() + i, sourceLocation.getLocation(i));
                    }
                }
            }
        }
    }
    
    protected void mergeDependencyManagement(final DependencyManagement target, final DependencyManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeDependencyManagement_Dependencies(target, source, sourceDominant, context);
    }
    
    protected void mergeDependencyManagement_Dependencies(final DependencyManagement target, final DependencyManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setDependencies((List)merge(target.getDependencies(), source.getDependencies(), sourceDominant, (KeyComputer<Object>)new ModelMerger.DependencyKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeParent(final Parent target, final Parent source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeParent_GroupId(target, source, sourceDominant, context);
        this.mergeParent_ArtifactId(target, source, sourceDominant, context);
        this.mergeParent_Version(target, source, sourceDominant, context);
        this.mergeParent_RelativePath(target, source, sourceDominant, context);
    }
    
    protected void mergeParent_GroupId(final Parent target, final Parent source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation((Object)"groupId", source.getLocation((Object)"groupId"));
        }
    }
    
    protected void mergeParent_ArtifactId(final Parent target, final Parent source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation((Object)"artifactId", source.getLocation((Object)"artifactId"));
        }
    }
    
    protected void mergeParent_Version(final Parent target, final Parent source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation((Object)"version", source.getLocation((Object)"version"));
        }
    }
    
    protected void mergeParent_RelativePath(final Parent target, final Parent source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getRelativePath();
        if (src != null && (sourceDominant || target.getRelativePath() == null)) {
            target.setRelativePath(src);
            target.setLocation((Object)"relativePath", source.getLocation((Object)"relativePath"));
        }
    }
    
    protected void mergeOrganization(final Organization target, final Organization source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeOrganization_Name(target, source, sourceDominant, context);
        this.mergeOrganization_Url(target, source, sourceDominant, context);
    }
    
    protected void mergeOrganization_Name(final Organization target, final Organization source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation((Object)"name", source.getLocation((Object)"name"));
        }
    }
    
    protected void mergeOrganization_Url(final Organization target, final Organization source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeLicense(final License target, final License source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeLicense_Name(target, source, sourceDominant, context);
        this.mergeLicense_Url(target, source, sourceDominant, context);
        this.mergeLicense_Distribution(target, source, sourceDominant, context);
        this.mergeLicense_Comments(target, source, sourceDominant, context);
    }
    
    protected void mergeLicense_Name(final License target, final License source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation((Object)"name", source.getLocation((Object)"name"));
        }
    }
    
    protected void mergeLicense_Url(final License target, final License source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeLicense_Distribution(final License target, final License source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDistribution();
        if (src != null && (sourceDominant || target.getDistribution() == null)) {
            target.setDistribution(src);
            target.setLocation((Object)"distribution", source.getLocation((Object)"distribution"));
        }
    }
    
    protected void mergeLicense_Comments(final License target, final License source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getComments();
        if (src != null && (sourceDominant || target.getComments() == null)) {
            target.setComments(src);
            target.setLocation((Object)"comments", source.getLocation((Object)"comments"));
        }
    }
    
    protected void mergeMailingList(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeMailingList_Name(target, source, sourceDominant, context);
        this.mergeMailingList_Subscribe(target, source, sourceDominant, context);
        this.mergeMailingList_Unsubscribe(target, source, sourceDominant, context);
        this.mergeMailingList_Post(target, source, sourceDominant, context);
        this.mergeMailingList_OtherArchives(target, source, sourceDominant, context);
    }
    
    protected void mergeMailingList_Name(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation((Object)"name", source.getLocation((Object)"name"));
        }
    }
    
    protected void mergeMailingList_Subscribe(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getSubscribe();
        if (src != null && (sourceDominant || target.getSubscribe() == null)) {
            target.setSubscribe(src);
            target.setLocation((Object)"subscribe", source.getLocation((Object)"subscribe"));
        }
    }
    
    protected void mergeMailingList_Unsubscribe(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUnsubscribe();
        if (src != null && (sourceDominant || target.getUnsubscribe() == null)) {
            target.setUnsubscribe(src);
            target.setLocation((Object)"unsubscribe", source.getLocation((Object)"unsubscribe"));
        }
    }
    
    protected void mergeMailingList_Post(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getPost();
        if (src != null && (sourceDominant || target.getPost() == null)) {
            target.setPost(src);
            target.setLocation((Object)"post", source.getLocation((Object)"post"));
        }
    }
    
    protected void mergeMailingList_Archive(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArchive();
        if (src != null && (sourceDominant || target.getArchive() == null)) {
            target.setArchive(src);
            target.setLocation((Object)"archive", source.getLocation((Object)"archive"));
        }
    }
    
    protected void mergeMailingList_OtherArchives(final MailingList target, final MailingList source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getOtherArchives();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getOtherArchives();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setOtherArchives((List)merged);
        }
    }
    
    protected void mergeDeveloper(final Developer target, final Developer source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeContributor(target, source, sourceDominant, context);
        this.mergeDeveloper_Id(target, source, sourceDominant, context);
    }
    
    protected void mergeDeveloper_Id(final Developer target, final Developer source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getId();
        if (src != null && (sourceDominant || target.getId() == null)) {
            target.setId(src);
            target.setLocation("id", source.getLocation("id"));
        }
    }
    
    protected void mergeContributor(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeContributor_Name(target, source, sourceDominant, context);
        this.mergeContributor_Email(target, source, sourceDominant, context);
        this.mergeContributor_Url(target, source, sourceDominant, context);
        this.mergeContributor_Organization(target, source, sourceDominant, context);
        this.mergeContributor_OrganizationUrl(target, source, sourceDominant, context);
        this.mergeContributor_Timezone(target, source, sourceDominant, context);
        this.mergeContributor_Roles(target, source, sourceDominant, context);
        this.mergeContributor_Properties(target, source, sourceDominant, context);
    }
    
    protected void mergeContributor_Name(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && (sourceDominant || target.getName() == null)) {
            target.setName(src);
            target.setLocation("name", source.getLocation("name"));
        }
    }
    
    protected void mergeContributor_Email(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getEmail();
        if (src != null && (sourceDominant || target.getEmail() == null)) {
            target.setEmail(src);
            target.setLocation("email", source.getLocation("email"));
        }
    }
    
    protected void mergeContributor_Url(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation("url", source.getLocation("url"));
        }
    }
    
    protected void mergeContributor_Organization(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getOrganization();
        if (src != null && (sourceDominant || target.getOrganization() == null)) {
            target.setOrganization(src);
            target.setLocation("organization", source.getLocation("organization"));
        }
    }
    
    protected void mergeContributor_OrganizationUrl(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getOrganizationUrl();
        if (src != null && (sourceDominant || target.getOrganizationUrl() == null)) {
            target.setOrganizationUrl(src);
            target.setLocation("organizationUrl", source.getLocation("organizationUrl"));
        }
    }
    
    protected void mergeContributor_Timezone(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getTimezone();
        if (src != null && (sourceDominant || target.getTimezone() == null)) {
            target.setTimezone(src);
            target.setLocation("timezone", source.getLocation("timezone"));
        }
    }
    
    protected void mergeContributor_Roles(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getRoles();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getRoles();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setRoles(merged);
        }
    }
    
    protected void mergeContributor_Properties(final Contributor target, final Contributor source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Properties merged = new Properties();
        if (sourceDominant) {
            merged.putAll(target.getProperties());
            merged.putAll(source.getProperties());
        }
        else {
            merged.putAll(source.getProperties());
            merged.putAll(target.getProperties());
        }
        target.setProperties(merged);
        target.setLocation("properties", InputLocation.merge(target.getLocation("properties"), source.getLocation("properties"), sourceDominant));
    }
    
    protected void mergeIssueManagement(final IssueManagement target, final IssueManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeIssueManagement_Url(target, source, sourceDominant, context);
        this.mergeIssueManagement_System(target, source, sourceDominant, context);
    }
    
    protected void mergeIssueManagement_System(final IssueManagement target, final IssueManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getSystem();
        if (src != null && (sourceDominant || target.getSystem() == null)) {
            target.setSystem(src);
            target.setLocation((Object)"system", source.getLocation((Object)"system"));
        }
    }
    
    protected void mergeIssueManagement_Url(final IssueManagement target, final IssueManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeScm(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeScm_ChildScmConnectionInheritAppendPath(target, source, sourceDominant, context);
        this.mergeScm_ChildScmDeveloperConnectionInheritAppendPath(target, source, sourceDominant, context);
        this.mergeScm_ChildScmUrlInheritAppendPath(target, source, sourceDominant, context);
        this.mergeScm_Url(target, source, sourceDominant, context);
        this.mergeScm_Connection(target, source, sourceDominant, context);
        this.mergeScm_DeveloperConnection(target, source, sourceDominant, context);
        this.mergeScm_Tag(target, source, sourceDominant, context);
    }
    
    protected void mergeScm_ChildScmConnectionInheritAppendPath(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChildScmConnectionInheritAppendPath();
        if (src != null && (sourceDominant || target.getChildScmConnectionInheritAppendPath() == null)) {
            target.setChildScmConnectionInheritAppendPath(src);
            target.setLocation((Object)"child.scm.connection.inherit.append.path", source.getLocation((Object)"child.scm.connection.inherit.append.path"));
        }
    }
    
    protected void mergeScm_ChildScmDeveloperConnectionInheritAppendPath(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChildScmDeveloperConnectionInheritAppendPath();
        if (src != null && (sourceDominant || target.getChildScmDeveloperConnectionInheritAppendPath() == null)) {
            target.setChildScmDeveloperConnectionInheritAppendPath(src);
            target.setLocation((Object)"child.scm.developerConnection.inherit.append.path", source.getLocation((Object)"child.scm.developerConnection.inherit.append.path"));
        }
    }
    
    protected void mergeScm_ChildScmUrlInheritAppendPath(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getChildScmUrlInheritAppendPath();
        if (src != null && (sourceDominant || target.getChildScmUrlInheritAppendPath() == null)) {
            target.setChildScmUrlInheritAppendPath(src);
            target.setLocation((Object)"child.scm.url.inherit.append.path", source.getLocation((Object)"child.scm.url.inherit.append.path"));
        }
    }
    
    protected void mergeScm_Url(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeScm_Connection(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getConnection();
        if (src != null && (sourceDominant || target.getConnection() == null)) {
            target.setConnection(src);
            target.setLocation((Object)"connection", source.getLocation((Object)"connection"));
        }
    }
    
    protected void mergeScm_DeveloperConnection(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDeveloperConnection();
        if (src != null && (sourceDominant || target.getDeveloperConnection() == null)) {
            target.setDeveloperConnection(src);
            target.setLocation((Object)"developerConnection", source.getLocation((Object)"developerConnection"));
        }
    }
    
    protected void mergeScm_Tag(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getTag();
        if (src != null && (sourceDominant || target.getTag() == null)) {
            target.setTag(src);
            target.setLocation((Object)"tag", source.getLocation((Object)"tag"));
        }
    }
    
    protected void mergeCiManagement(final CiManagement target, final CiManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeCiManagement_System(target, source, sourceDominant, context);
        this.mergeCiManagement_Url(target, source, sourceDominant, context);
        this.mergeCiManagement_Notifiers(target, source, sourceDominant, context);
    }
    
    protected void mergeCiManagement_System(final CiManagement target, final CiManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getSystem();
        if (src != null && (sourceDominant || target.getSystem() == null)) {
            target.setSystem(src);
            target.setLocation((Object)"system", source.getLocation((Object)"system"));
        }
    }
    
    protected void mergeCiManagement_Url(final CiManagement target, final CiManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null && (sourceDominant || target.getUrl() == null)) {
            target.setUrl(src);
            target.setLocation((Object)"url", source.getLocation((Object)"url"));
        }
    }
    
    protected void mergeCiManagement_Notifiers(final CiManagement target, final CiManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setNotifiers((List)merge(target.getNotifiers(), source.getNotifiers(), sourceDominant, (KeyComputer<Object>)new ModelMerger.NotifierKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeNotifier(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeNotifier_Type(target, source, sourceDominant, context);
        this.mergeNotifier_Address(target, source, sourceDominant, context);
        this.mergeNotifier_Configuration(target, source, sourceDominant, context);
        this.mergeNotifier_SendOnError(target, source, sourceDominant, context);
        this.mergeNotifier_SendOnFailure(target, source, sourceDominant, context);
        this.mergeNotifier_SendOnSuccess(target, source, sourceDominant, context);
        this.mergeNotifier_SendOnWarning(target, source, sourceDominant, context);
    }
    
    protected void mergeNotifier_Type(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getType();
        if (src != null && (sourceDominant || target.getType() == null)) {
            target.setType(src);
        }
    }
    
    protected void mergeNotifier_Address(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getAddress();
        if (src != null && (sourceDominant || target.getAddress() == null)) {
            target.setAddress(src);
        }
    }
    
    protected void mergeNotifier_Configuration(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Properties merged = new Properties();
        if (sourceDominant) {
            merged.putAll(target.getConfiguration());
            merged.putAll(source.getConfiguration());
        }
        else {
            merged.putAll(source.getConfiguration());
            merged.putAll(target.getConfiguration());
        }
        target.setConfiguration(merged);
    }
    
    protected void mergeNotifier_SendOnError(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant) {
            target.setSendOnError(source.isSendOnError());
        }
    }
    
    protected void mergeNotifier_SendOnFailure(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant) {
            target.setSendOnFailure(source.isSendOnFailure());
        }
    }
    
    protected void mergeNotifier_SendOnSuccess(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant) {
            target.setSendOnSuccess(source.isSendOnSuccess());
        }
    }
    
    protected void mergeNotifier_SendOnWarning(final Notifier target, final Notifier source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant) {
            target.setSendOnWarning(source.isSendOnWarning());
        }
    }
    
    protected void mergePrerequisites(final Prerequisites target, final Prerequisites source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePrerequisites_Maven(target, source, sourceDominant, context);
    }
    
    protected void mergePrerequisites_Maven(final Prerequisites target, final Prerequisites source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getMaven();
        if (src != null && (sourceDominant || target.getMaven() == null)) {
            target.setMaven(src);
            target.setLocation((Object)"maven", source.getLocation((Object)"maven"));
        }
    }
    
    protected void mergeBuild(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeBuildBase(target, source, sourceDominant, context);
        this.mergeBuild_SourceDirectory(target, source, sourceDominant, context);
        this.mergeBuild_ScriptSourceDirectory(target, source, sourceDominant, context);
        this.mergeBuild_TestSourceDirectory(target, source, sourceDominant, context);
        this.mergeBuild_OutputDirectory(target, source, sourceDominant, context);
        this.mergeBuild_TestOutputDirectory(target, source, sourceDominant, context);
        this.mergeBuild_Extensions(target, source, sourceDominant, context);
    }
    
    protected void mergeBuild_SourceDirectory(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getSourceDirectory();
        if (src != null && (sourceDominant || target.getSourceDirectory() == null)) {
            target.setSourceDirectory(src);
            target.setLocation("sourceDirectory", source.getLocation("sourceDirectory"));
        }
    }
    
    protected void mergeBuild_ScriptSourceDirectory(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getScriptSourceDirectory();
        if (src != null && (sourceDominant || target.getScriptSourceDirectory() == null)) {
            target.setScriptSourceDirectory(src);
            target.setLocation("scriptSourceDirectory", source.getLocation("scriptSourceDirectory"));
        }
    }
    
    protected void mergeBuild_TestSourceDirectory(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getTestSourceDirectory();
        if (src != null && (sourceDominant || target.getTestSourceDirectory() == null)) {
            target.setTestSourceDirectory(src);
            target.setLocation("testSourceDirectory", source.getLocation("testSourceDirectory"));
        }
    }
    
    protected void mergeBuild_OutputDirectory(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getOutputDirectory();
        if (src != null && (sourceDominant || target.getOutputDirectory() == null)) {
            target.setOutputDirectory(src);
            target.setLocation("outputDirectory", source.getLocation("outputDirectory"));
        }
    }
    
    protected void mergeBuild_TestOutputDirectory(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getTestOutputDirectory();
        if (src != null && (sourceDominant || target.getTestOutputDirectory() == null)) {
            target.setTestOutputDirectory(src);
            target.setLocation("testOutputDirectory", source.getLocation("testOutputDirectory"));
        }
    }
    
    protected void mergeBuild_Extensions(final Build target, final Build source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setExtensions(merge(target.getExtensions(), source.getExtensions(), sourceDominant, (KeyComputer<Extension>)new ModelMerger.ExtensionKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeExtension(final Extension target, final Extension source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeExtension_GroupId(target, source, sourceDominant, context);
        this.mergeExtension_ArtifactId(target, source, sourceDominant, context);
        this.mergeExtension_Version(target, source, sourceDominant, context);
    }
    
    protected void mergeExtension_GroupId(final Extension target, final Extension source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation((Object)"groupId", source.getLocation((Object)"groupId"));
        }
    }
    
    protected void mergeExtension_ArtifactId(final Extension target, final Extension source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation((Object)"artifactId", source.getLocation((Object)"artifactId"));
        }
    }
    
    protected void mergeExtension_Version(final Extension target, final Extension source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation((Object)"version", source.getLocation((Object)"version"));
        }
    }
    
    protected void mergeBuildBase(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePluginConfiguration(target, source, sourceDominant, context);
        this.mergeBuildBase_DefaultGoal(target, source, sourceDominant, context);
        this.mergeBuildBase_FinalName(target, source, sourceDominant, context);
        this.mergeBuildBase_Directory(target, source, sourceDominant, context);
        this.mergeBuildBase_Resources(target, source, sourceDominant, context);
        this.mergeBuildBase_TestResources(target, source, sourceDominant, context);
        this.mergeBuildBase_Filters(target, source, sourceDominant, context);
    }
    
    protected void mergeBuildBase_DefaultGoal(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDefaultGoal();
        if (src != null && (sourceDominant || target.getDefaultGoal() == null)) {
            target.setDefaultGoal(src);
            target.setLocation("defaultGoal", source.getLocation("defaultGoal"));
        }
    }
    
    protected void mergeBuildBase_Directory(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDirectory();
        if (src != null && (sourceDominant || target.getDirectory() == null)) {
            target.setDirectory(src);
            target.setLocation("directory", source.getLocation("directory"));
        }
    }
    
    protected void mergeBuildBase_FinalName(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getFinalName();
        if (src != null && (sourceDominant || target.getFinalName() == null)) {
            target.setFinalName(src);
            target.setLocation("finalName", source.getLocation("finalName"));
        }
    }
    
    protected void mergeBuildBase_Filters(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getFilters();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getFilters();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setFilters(merged);
        }
    }
    
    protected void mergeBuildBase_Resources(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setResources(merge(target.getResources(), source.getResources(), sourceDominant, (KeyComputer<Resource>)new ModelMerger.ResourceKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeBuildBase_TestResources(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setTestResources(merge(target.getTestResources(), source.getTestResources(), sourceDominant, (KeyComputer<Resource>)new ModelMerger.ResourceKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergePluginConfiguration(final PluginConfiguration target, final PluginConfiguration source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePluginContainer(target, source, sourceDominant, context);
        this.mergePluginConfiguration_PluginManagement(target, source, sourceDominant, context);
    }
    
    protected void mergePluginConfiguration_PluginManagement(final PluginConfiguration target, final PluginConfiguration source, final boolean sourceDominant, final Map<Object, Object> context) {
        final PluginManagement src = source.getPluginManagement();
        if (src != null) {
            PluginManagement tgt = target.getPluginManagement();
            if (tgt == null) {
                tgt = new PluginManagement();
                target.setPluginManagement(tgt);
            }
            this.mergePluginManagement(tgt, src, sourceDominant, context);
        }
    }
    
    protected void mergePluginContainer(final PluginContainer target, final PluginContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePluginContainer_Plugins(target, source, sourceDominant, context);
    }
    
    protected void mergePluginContainer_Plugins(final PluginContainer target, final PluginContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setPlugins(merge(target.getPlugins(), source.getPlugins(), sourceDominant, (KeyComputer<Plugin>)new ModelMerger.PluginKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergePluginManagement(final PluginManagement target, final PluginManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePluginContainer(target, source, sourceDominant, context);
    }
    
    protected void mergePlugin(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeConfigurationContainer(target, source, sourceDominant, context);
        this.mergePlugin_GroupId(target, source, sourceDominant, context);
        this.mergePlugin_ArtifactId(target, source, sourceDominant, context);
        this.mergePlugin_Version(target, source, sourceDominant, context);
        this.mergePlugin_Extensions(target, source, sourceDominant, context);
        this.mergePlugin_Dependencies(target, source, sourceDominant, context);
        this.mergePlugin_Executions(target, source, sourceDominant, context);
    }
    
    protected void mergePlugin_GroupId(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getGroupId();
        if (src != null && (sourceDominant || target.getGroupId() == null)) {
            target.setGroupId(src);
            target.setLocation("groupId", source.getLocation("groupId"));
        }
    }
    
    protected void mergePlugin_ArtifactId(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getArtifactId();
        if (src != null && (sourceDominant || target.getArtifactId() == null)) {
            target.setArtifactId(src);
            target.setLocation("artifactId", source.getLocation("artifactId"));
        }
    }
    
    protected void mergePlugin_Version(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getVersion();
        if (src != null && (sourceDominant || target.getVersion() == null)) {
            target.setVersion(src);
            target.setLocation("version", source.getLocation("version"));
        }
    }
    
    protected void mergePlugin_Extensions(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getExtensions();
        if (src != null && (sourceDominant || target.getExtensions() == null)) {
            target.setExtensions(src);
            target.setLocation("extensions", source.getLocation("extensions"));
        }
    }
    
    protected void mergePlugin_Dependencies(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setDependencies(merge(target.getDependencies(), source.getDependencies(), sourceDominant, (KeyComputer<Dependency>)new ModelMerger.DependencyKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergePlugin_Executions(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        target.setExecutions(merge(target.getExecutions(), source.getExecutions(), sourceDominant, (KeyComputer<PluginExecution>)new ModelMerger.ExecutionKeyComputer(this, (ModelMerger.ModelMerger$1)null)));
    }
    
    protected void mergeConfigurationContainer(final ConfigurationContainer target, final ConfigurationContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeConfigurationContainer_Inherited(target, source, sourceDominant, context);
        this.mergeConfigurationContainer_Configuration(target, source, sourceDominant, context);
    }
    
    protected void mergeConfigurationContainer_Inherited(final ConfigurationContainer target, final ConfigurationContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getInherited();
        if (src != null && (sourceDominant || target.getInherited() == null)) {
            target.setInherited(src);
            target.setLocation("inherited", source.getLocation("inherited"));
        }
    }
    
    protected void mergeConfigurationContainer_Configuration(final ConfigurationContainer target, final ConfigurationContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Xpp3Dom src = (Xpp3Dom)source.getConfiguration();
        if (src != null) {
            Xpp3Dom tgt = (Xpp3Dom)target.getConfiguration();
            if (sourceDominant || tgt == null) {
                tgt = Xpp3Dom.mergeXpp3Dom(new Xpp3Dom(src), tgt);
            }
            else {
                tgt = Xpp3Dom.mergeXpp3Dom(tgt, src);
            }
            target.setConfiguration(tgt);
        }
    }
    
    protected void mergePluginExecution(final PluginExecution target, final PluginExecution source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeConfigurationContainer(target, source, sourceDominant, context);
        this.mergePluginExecution_Id(target, source, sourceDominant, context);
        this.mergePluginExecution_Phase(target, source, sourceDominant, context);
        this.mergePluginExecution_Goals(target, source, sourceDominant, context);
    }
    
    protected void mergePluginExecution_Id(final PluginExecution target, final PluginExecution source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getId();
        if (src != null && (sourceDominant || target.getId() == null)) {
            target.setId(src);
            target.setLocation("id", source.getLocation("id"));
        }
    }
    
    protected void mergePluginExecution_Phase(final PluginExecution target, final PluginExecution source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getPhase();
        if (src != null && (sourceDominant || target.getPhase() == null)) {
            target.setPhase(src);
            target.setLocation("phase", source.getLocation("phase"));
        }
    }
    
    protected void mergePluginExecution_Goals(final PluginExecution target, final PluginExecution source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getGoals();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getGoals();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setGoals(merged);
        }
    }
    
    protected void mergeResource(final Resource target, final Resource source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeFileSet(target, source, sourceDominant, context);
        this.mergeResource_TargetPath(target, source, sourceDominant, context);
        this.mergeResource_Filtering(target, source, sourceDominant, context);
        this.mergeResource_MergeId(target, source, sourceDominant, context);
    }
    
    protected void mergeResource_TargetPath(final Resource target, final Resource source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getTargetPath();
        if (src != null && (sourceDominant || target.getTargetPath() == null)) {
            target.setTargetPath(src);
            target.setLocation("targetPath", source.getLocation("targetPath"));
        }
    }
    
    protected void mergeResource_Filtering(final Resource target, final Resource source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getFiltering();
        if (src != null && (sourceDominant || target.getFiltering() == null)) {
            target.setFiltering(src);
            target.setLocation("filtering", source.getLocation("filtering"));
        }
    }
    
    protected void mergeResource_MergeId(final Resource target, final Resource source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getMergeId();
        if (src != null && (sourceDominant || target.getMergeId() == null)) {
            target.setMergeId(src);
        }
    }
    
    protected void mergeFileSet(final FileSet target, final FileSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePatternSet(target, source, sourceDominant, context);
        this.mergeFileSet_Directory(target, source, sourceDominant, context);
    }
    
    protected void mergeFileSet_Directory(final FileSet target, final FileSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDirectory();
        if (src != null && (sourceDominant || target.getDirectory() == null)) {
            target.setDirectory(src);
            target.setLocation("directory", source.getLocation("directory"));
        }
    }
    
    protected void mergePatternSet(final PatternSet target, final PatternSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergePatternSet_Includes(target, source, sourceDominant, context);
        this.mergePatternSet_Excludes(target, source, sourceDominant, context);
    }
    
    protected void mergePatternSet_Includes(final PatternSet target, final PatternSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getIncludes();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getIncludes();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setIncludes(merged);
        }
    }
    
    protected void mergePatternSet_Excludes(final PatternSet target, final PatternSet source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getExcludes();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getExcludes();
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            merged.addAll(src);
            target.setExcludes(merged);
        }
    }
    
    protected void mergeProfile(final Profile target, final Profile source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeModelBase(target, source, sourceDominant, context);
    }
    
    protected void mergeActivation(final Activation target, final Activation source, final boolean sourceDominant, final Map<Object, Object> context) {
    }
    
    protected Object getDependencyKey(final Dependency dependency) {
        return dependency;
    }
    
    protected Object getPluginKey(final Plugin plugin) {
        return plugin;
    }
    
    protected Object getPluginExecutionKey(final PluginExecution pluginExecution) {
        return pluginExecution;
    }
    
    protected Object getReportPluginKey(final ReportPlugin reportPlugin) {
        return reportPlugin;
    }
    
    protected Object getReportSetKey(final ReportSet reportSet) {
        return reportSet;
    }
    
    protected Object getLicenseKey(final License license) {
        return license;
    }
    
    protected Object getMailingListKey(final MailingList mailingList) {
        return mailingList;
    }
    
    protected Object getDeveloperKey(final Developer developer) {
        return developer;
    }
    
    protected Object getContributorKey(final Contributor contributor) {
        return contributor;
    }
    
    protected Object getProfileKey(final Profile profile) {
        return profile;
    }
    
    protected Object getRepositoryKey(final Repository repository) {
        return this.getRepositoryBaseKey(repository);
    }
    
    protected Object getRepositoryBaseKey(final RepositoryBase repositoryBase) {
        return repositoryBase;
    }
    
    protected Object getNotifierKey(final Notifier notifier) {
        return notifier;
    }
    
    protected Object getResourceKey(final Resource resource) {
        return resource;
    }
    
    protected Object getExtensionKey(final Extension extension) {
        return extension;
    }
    
    protected Object getExclusionKey(final Exclusion exclusion) {
        return exclusion;
    }
    
    private static <T> List<T> merge(final List<T> tgt, final List<T> src, final boolean sourceDominant, final KeyComputer<T> computer) {
        return merge(tgt, src, computer, (Remapping<T>)new ModelMerger.SourceDominant(sourceDominant));
    }
    
    private static <T> List<T> merge(final List<T> tgt, final List<T> src, final KeyComputer<T> computer, final Remapping<T> remapping) {
        if (src.isEmpty()) {
            return tgt;
        }
        ModelMerger.MergingList<T> list;
        if (tgt instanceof ModelMerger.MergingList) {
            list = (ModelMerger.MergingList<T>)tgt;
        }
        else {
            list = (ModelMerger.MergingList<T>)new ModelMerger.MergingList((KeyComputer)computer, src.size() + tgt.size());
            list.mergeAll((Collection)tgt, (Remapping)new ModelMerger.SourceDominant(true));
        }
        list.mergeAll((Collection)src, (Remapping)remapping);
        return (List<T>)list;
    }
    
    private interface KeyComputer<T>
    {
        Object key(final T p0);
    }
    
    private interface Remapping<T>
    {
        T merge(final T p0, final T p1);
    }
}
