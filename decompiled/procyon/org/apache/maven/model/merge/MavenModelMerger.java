// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.merge;

import org.apache.maven.model.Exclusion;
import org.apache.maven.model.Extension;
import org.apache.maven.model.RepositoryBase;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.ReportSet;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.Scm;
import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.Site;
import org.apache.maven.model.DeploymentRepository;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.BuildBase;
import java.util.Iterator;
import org.apache.maven.model.Repository;
import java.util.LinkedHashMap;
import java.util.Set;
import org.apache.maven.model.InputLocation;
import java.util.LinkedHashSet;
import org.apache.maven.model.ModelBase;
import org.apache.maven.model.MailingList;
import org.apache.maven.model.Contributor;
import org.apache.maven.model.Developer;
import java.util.List;
import java.util.Collection;
import org.apache.maven.model.License;
import java.util.ArrayList;
import org.apache.maven.model.CiManagement;
import org.apache.maven.model.IssueManagement;
import org.apache.maven.model.Organization;
import java.util.Map;
import org.apache.maven.model.Model;

public class MavenModelMerger extends ModelMerger
{
    public static final String CHILD_PATH_ADJUSTMENT = "child-path-adjustment";
    public static final String ARTIFACT_ID = "artifact-id";
    
    @Override
    protected void mergeModel(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        context.put("artifact-id", target.getArtifactId());
        super.mergeModel(target, source, sourceDominant, context);
    }
    
    @Override
    protected void mergeModel_Name(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getName();
        if (src != null && sourceDominant) {
            target.setName(src);
            target.setLocation("name", source.getLocation("name"));
        }
    }
    
    @Override
    protected void mergeModel_Url(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null) {
            if (sourceDominant) {
                target.setUrl(src);
                target.setLocation("url", source.getLocation("url"));
            }
            else if (target.getUrl() == null) {
                target.setUrl(this.extrapolateChildUrl(src, source.isChildProjectUrlInheritAppendPath(), context));
                target.setLocation("url", source.getLocation("url"));
            }
        }
    }
    
    @Override
    protected void mergeModel_Organization(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Organization src = source.getOrganization();
        if (src != null) {
            Organization tgt = target.getOrganization();
            if (tgt == null) {
                tgt = new Organization();
                tgt.setLocation((Object)"", src.getLocation((Object)""));
                target.setOrganization(tgt);
                this.mergeOrganization(tgt, src, sourceDominant, context);
            }
        }
    }
    
    @Override
    protected void mergeModel_IssueManagement(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final IssueManagement src = source.getIssueManagement();
        if (src != null) {
            IssueManagement tgt = target.getIssueManagement();
            if (tgt == null) {
                tgt = new IssueManagement();
                tgt.setLocation((Object)"", src.getLocation((Object)""));
                target.setIssueManagement(tgt);
                this.mergeIssueManagement(tgt, src, sourceDominant, context);
            }
        }
    }
    
    @Override
    protected void mergeModel_CiManagement(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        final CiManagement src = source.getCiManagement();
        if (src != null) {
            CiManagement tgt = target.getCiManagement();
            if (tgt == null) {
                tgt = new CiManagement();
                tgt.setLocation((Object)"", src.getLocation((Object)""));
                target.setCiManagement(tgt);
                this.mergeCiManagement(tgt, src, sourceDominant, context);
            }
        }
    }
    
    @Override
    protected void mergeModel_ModelVersion(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
    }
    
    @Override
    protected void mergeModel_ArtifactId(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
    }
    
    @Override
    protected void mergeModel_Profiles(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
    }
    
    @Override
    protected void mergeModel_Prerequisites(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
    }
    
    @Override
    protected void mergeModel_Licenses(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (target.getLicenses().isEmpty()) {
            target.setLicenses(new ArrayList<License>(source.getLicenses()));
        }
    }
    
    @Override
    protected void mergeModel_Developers(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (target.getDevelopers().isEmpty()) {
            target.setDevelopers(new ArrayList<Developer>(source.getDevelopers()));
        }
    }
    
    @Override
    protected void mergeModel_Contributors(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (target.getContributors().isEmpty()) {
            target.setContributors(new ArrayList<Contributor>(source.getContributors()));
        }
    }
    
    @Override
    protected void mergeModel_MailingLists(final Model target, final Model source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (target.getMailingLists().isEmpty()) {
            target.setMailingLists(new ArrayList<MailingList>(source.getMailingLists()));
        }
    }
    
    @Override
    protected void mergeModelBase_Modules(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getModules();
        if (!src.isEmpty() && sourceDominant) {
            final List<Integer> indices = new ArrayList<Integer>();
            final List<String> tgt = target.getModules();
            final Set<String> excludes = new LinkedHashSet<String>(tgt);
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            for (int i = 0, n = tgt.size(); i < n; ++i) {
                indices.add(i);
            }
            for (int i = 0, n = src.size(); i < n; ++i) {
                final String s = src.get(i);
                if (!excludes.contains(s)) {
                    merged.add(s);
                    indices.add(~i);
                }
            }
            target.setModules(merged);
            target.setLocation("modules", InputLocation.merge(target.getLocation("modules"), source.getLocation("modules"), indices));
        }
    }
    
    @Override
    protected void mergeModelBase_Repositories(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<Repository> src = source.getRepositories();
        if (!src.isEmpty()) {
            final List<Repository> tgt = target.getRepositories();
            final Map<Object, Repository> merged = new LinkedHashMap<Object, Repository>((src.size() + tgt.size()) * 2);
            List<Repository> dominant;
            List<Repository> recessive;
            if (sourceDominant) {
                dominant = src;
                recessive = tgt;
            }
            else {
                dominant = tgt;
                recessive = src;
            }
            for (final Repository element : dominant) {
                final Object key = this.getRepositoryKey(element);
                merged.put(key, element);
            }
            for (final Repository element : recessive) {
                final Object key = this.getRepositoryKey(element);
                if (!merged.containsKey(key)) {
                    merged.put(key, element);
                }
            }
            target.setRepositories(new ArrayList<Repository>(merged.values()));
        }
    }
    
    @Override
    protected void mergeModelBase_PluginRepositories(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<Repository> src = source.getPluginRepositories();
        if (!src.isEmpty()) {
            final List<Repository> tgt = target.getPluginRepositories();
            final Map<Object, Repository> merged = new LinkedHashMap<Object, Repository>((src.size() + tgt.size()) * 2);
            List<Repository> dominant;
            List<Repository> recessive;
            if (sourceDominant) {
                dominant = src;
                recessive = tgt;
            }
            else {
                dominant = tgt;
                recessive = src;
            }
            for (final Repository element : dominant) {
                final Object key = this.getRepositoryKey(element);
                merged.put(key, element);
            }
            for (final Repository element : recessive) {
                final Object key = this.getRepositoryKey(element);
                if (!merged.containsKey(key)) {
                    merged.put(key, element);
                }
            }
            target.setPluginRepositories(new ArrayList<Repository>(merged.values()));
        }
    }
    
    @Override
    protected void mergeBuildBase_Filters(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getFilters();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getFilters();
            final Set<String> excludes = new LinkedHashSet<String>(tgt);
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            for (final String s : src) {
                if (!excludes.contains(s)) {
                    merged.add(s);
                }
            }
            target.setFilters(merged);
        }
    }
    
    @Override
    protected void mergeBuildBase_Resources(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant || target.getResources().isEmpty()) {
            super.mergeBuildBase_Resources(target, source, sourceDominant, context);
        }
    }
    
    @Override
    protected void mergeBuildBase_TestResources(final BuildBase target, final BuildBase source, final boolean sourceDominant, final Map<Object, Object> context) {
        if (sourceDominant || target.getTestResources().isEmpty()) {
            super.mergeBuildBase_TestResources(target, source, sourceDominant, context);
        }
    }
    
    @Override
    protected void mergeDistributionManagement_Repository(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DeploymentRepository src = source.getRepository();
        if (src != null) {
            DeploymentRepository tgt = target.getRepository();
            if (sourceDominant || tgt == null) {
                tgt = new DeploymentRepository();
                tgt.setLocation("", src.getLocation(""));
                target.setRepository(tgt);
                this.mergeDeploymentRepository(tgt, src, sourceDominant, context);
            }
        }
    }
    
    @Override
    protected void mergeDistributionManagement_SnapshotRepository(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final DeploymentRepository src = source.getSnapshotRepository();
        if (src != null) {
            DeploymentRepository tgt = target.getSnapshotRepository();
            if (sourceDominant || tgt == null) {
                tgt = new DeploymentRepository();
                tgt.setLocation("", src.getLocation(""));
                target.setSnapshotRepository(tgt);
                this.mergeDeploymentRepository(tgt, src, sourceDominant, context);
            }
        }
    }
    
    @Override
    protected void mergeDistributionManagement_Site(final DistributionManagement target, final DistributionManagement source, final boolean sourceDominant, final Map<Object, Object> context) {
        final Site src = source.getSite();
        if (src != null) {
            Site tgt = target.getSite();
            if (sourceDominant || tgt == null || this.isSiteEmpty(tgt)) {
                if (tgt == null) {
                    tgt = new Site();
                }
                tgt.setLocation((Object)"", src.getLocation((Object)""));
                target.setSite(tgt);
                this.mergeSite(tgt, src, sourceDominant, context);
            }
            this.mergeSite_ChildSiteUrlInheritAppendPath(tgt, src, sourceDominant, context);
        }
    }
    
    @Override
    protected void mergeSite(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        this.mergeSite_Id(target, source, sourceDominant, context);
        this.mergeSite_Name(target, source, sourceDominant, context);
        this.mergeSite_Url(target, source, sourceDominant, context);
    }
    
    protected boolean isSiteEmpty(final Site site) {
        return StringUtils.isEmpty(site.getId()) && StringUtils.isEmpty(site.getName()) && StringUtils.isEmpty(site.getUrl());
    }
    
    @Override
    protected void mergeSite_Url(final Site target, final Site source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null) {
            if (sourceDominant) {
                target.setUrl(src);
                target.setLocation((Object)"url", source.getLocation((Object)"url"));
            }
            else if (target.getUrl() == null) {
                target.setUrl(this.extrapolateChildUrl(src, source.isChildSiteUrlInheritAppendPath(), context));
                target.setLocation((Object)"url", source.getLocation((Object)"url"));
            }
        }
    }
    
    @Override
    protected void mergeScm_Url(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getUrl();
        if (src != null) {
            if (sourceDominant) {
                target.setUrl(src);
                target.setLocation((Object)"url", source.getLocation((Object)"url"));
            }
            else if (target.getUrl() == null) {
                target.setUrl(this.extrapolateChildUrl(src, source.isChildScmUrlInheritAppendPath(), context));
                target.setLocation((Object)"url", source.getLocation((Object)"url"));
            }
        }
    }
    
    @Override
    protected void mergeScm_Connection(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getConnection();
        if (src != null) {
            if (sourceDominant) {
                target.setConnection(src);
                target.setLocation((Object)"connection", source.getLocation((Object)"connection"));
            }
            else if (target.getConnection() == null) {
                target.setConnection(this.extrapolateChildUrl(src, source.isChildScmConnectionInheritAppendPath(), context));
                target.setLocation((Object)"connection", source.getLocation((Object)"connection"));
            }
        }
    }
    
    @Override
    protected void mergeScm_DeveloperConnection(final Scm target, final Scm source, final boolean sourceDominant, final Map<Object, Object> context) {
        final String src = source.getDeveloperConnection();
        if (src != null) {
            if (sourceDominant) {
                target.setDeveloperConnection(src);
                target.setLocation((Object)"developerConnection", source.getLocation((Object)"developerConnection"));
            }
            else if (target.getDeveloperConnection() == null) {
                final String e = this.extrapolateChildUrl(src, source.isChildScmDeveloperConnectionInheritAppendPath(), context);
                target.setDeveloperConnection(e);
                target.setLocation((Object)"developerConnection", source.getLocation((Object)"developerConnection"));
            }
        }
    }
    
    @Override
    protected void mergePlugin_Executions(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<PluginExecution> src = source.getExecutions();
        if (!src.isEmpty()) {
            final List<PluginExecution> tgt = target.getExecutions();
            final Map<Object, PluginExecution> merged = new LinkedHashMap<Object, PluginExecution>((src.size() + tgt.size()) * 2);
            for (final PluginExecution element : src) {
                if (!sourceDominant) {
                    if (element.getInherited() != null) {
                        if (!element.isInherited()) {
                            continue;
                        }
                    }
                    else if (!source.isInherited()) {
                        continue;
                    }
                }
                final Object key = this.getPluginExecutionKey(element);
                merged.put(key, element);
            }
            for (final PluginExecution element : tgt) {
                final Object key = this.getPluginExecutionKey(element);
                final PluginExecution existing = merged.get(key);
                if (existing != null) {
                    this.mergePluginExecution(element, existing, sourceDominant, context);
                }
                merged.put(key, element);
            }
            target.setExecutions(new ArrayList<PluginExecution>(merged.values()));
        }
    }
    
    @Override
    protected void mergePluginExecution_Goals(final PluginExecution target, final PluginExecution source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<String> src = source.getGoals();
        if (!src.isEmpty()) {
            final List<String> tgt = target.getGoals();
            final Set<String> excludes = new LinkedHashSet<String>(tgt);
            final List<String> merged = new ArrayList<String>(tgt.size() + src.size());
            merged.addAll(tgt);
            for (final String s : src) {
                if (!excludes.contains(s)) {
                    merged.add(s);
                }
            }
            target.setGoals(merged);
        }
    }
    
    @Override
    protected void mergeReportPlugin_ReportSets(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
        final List<ReportSet> src = source.getReportSets();
        if (!src.isEmpty()) {
            final List<ReportSet> tgt = target.getReportSets();
            final Map<Object, ReportSet> merged = new LinkedHashMap<Object, ReportSet>((src.size() + tgt.size()) * 2);
            for (final ReportSet rset : src) {
                if (!sourceDominant) {
                    if (rset.getInherited() != null) {
                        if (!rset.isInherited()) {
                            continue;
                        }
                    }
                    else if (!source.isInherited()) {
                        continue;
                    }
                }
                final Object key = this.getReportSetKey(rset);
                merged.put(key, rset);
            }
            for (final ReportSet element : tgt) {
                final Object key = this.getReportSetKey(element);
                final ReportSet existing = merged.get(key);
                if (existing != null) {
                    this.mergeReportSet(element, existing, sourceDominant, context);
                }
                merged.put(key, element);
            }
            target.setReportSets(new ArrayList<ReportSet>(merged.values()));
        }
    }
    
    @Override
    protected Object getDependencyKey(final Dependency dependency) {
        return dependency.getManagementKey();
    }
    
    @Override
    protected Object getPluginKey(final Plugin plugin) {
        return plugin.getKey();
    }
    
    @Override
    protected Object getPluginExecutionKey(final PluginExecution pluginExecution) {
        return pluginExecution.getId();
    }
    
    @Override
    protected Object getReportPluginKey(final ReportPlugin reportPlugin) {
        return reportPlugin.getKey();
    }
    
    @Override
    protected Object getReportSetKey(final ReportSet reportSet) {
        return reportSet.getId();
    }
    
    @Override
    protected Object getRepositoryBaseKey(final RepositoryBase repositoryBase) {
        return repositoryBase.getId();
    }
    
    @Override
    protected Object getExtensionKey(final Extension extension) {
        return extension.getGroupId() + ':' + extension.getArtifactId();
    }
    
    @Override
    protected Object getExclusionKey(final Exclusion exclusion) {
        return exclusion.getGroupId() + ':' + exclusion.getArtifactId();
    }
    
    protected String extrapolateChildUrl(final String parentUrl, final boolean appendPath, final Map<Object, Object> context) {
        return parentUrl;
    }
}
