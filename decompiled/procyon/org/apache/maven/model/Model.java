// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.ArrayList;
import java.io.File;
import java.util.List;
import java.io.Serializable;

public class Model extends ModelBase implements Serializable, Cloneable
{
    private String modelVersion;
    private Parent parent;
    private String groupId;
    private String artifactId;
    private String version;
    private String packaging;
    private String name;
    private String description;
    private String url;
    private String childProjectUrlInheritAppendPath;
    private String inceptionYear;
    private Organization organization;
    private List<License> licenses;
    private List<Developer> developers;
    private List<Contributor> contributors;
    private List<MailingList> mailingLists;
    private Prerequisites prerequisites;
    private Scm scm;
    private IssueManagement issueManagement;
    private CiManagement ciManagement;
    private Build build;
    private List<Profile> profiles;
    private String modelEncoding;
    private File pomFile;
    
    public Model() {
        this.packaging = "jar";
        this.modelEncoding = "UTF-8";
    }
    
    public void addContributor(final Contributor contributor) {
        this.getContributors().add(contributor);
    }
    
    public void addDeveloper(final Developer developer) {
        this.getDevelopers().add(developer);
    }
    
    public void addLicense(final License license) {
        this.getLicenses().add(license);
    }
    
    public void addMailingList(final MailingList mailingList) {
        this.getMailingLists().add(mailingList);
    }
    
    public void addProfile(final Profile profile) {
        this.getProfiles().add(profile);
    }
    
    @Override
    public Model clone() {
        try {
            final Model copy = (Model)super.clone();
            if (this.parent != null) {
                copy.parent = this.parent.clone();
            }
            if (this.organization != null) {
                copy.organization = this.organization.clone();
            }
            if (this.licenses != null) {
                copy.licenses = new ArrayList<License>();
                for (final License item : this.licenses) {
                    copy.licenses.add(item.clone());
                }
            }
            if (this.developers != null) {
                copy.developers = new ArrayList<Developer>();
                for (final Developer item2 : this.developers) {
                    copy.developers.add(item2.clone());
                }
            }
            if (this.contributors != null) {
                copy.contributors = new ArrayList<Contributor>();
                for (final Contributor item3 : this.contributors) {
                    copy.contributors.add(item3.clone());
                }
            }
            if (this.mailingLists != null) {
                copy.mailingLists = new ArrayList<MailingList>();
                for (final MailingList item4 : this.mailingLists) {
                    copy.mailingLists.add(item4.clone());
                }
            }
            if (this.prerequisites != null) {
                copy.prerequisites = this.prerequisites.clone();
            }
            if (this.scm != null) {
                copy.scm = this.scm.clone();
            }
            if (this.issueManagement != null) {
                copy.issueManagement = this.issueManagement.clone();
            }
            if (this.ciManagement != null) {
                copy.ciManagement = this.ciManagement.clone();
            }
            if (this.build != null) {
                copy.build = this.build.clone();
            }
            if (this.profiles != null) {
                copy.profiles = new ArrayList<Profile>();
                for (final Profile item5 : this.profiles) {
                    copy.profiles.add(item5.clone());
                }
            }
            this.cloneHook(copy);
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getArtifactId() {
        return this.artifactId;
    }
    
    public Build getBuild() {
        return this.build;
    }
    
    public String getChildProjectUrlInheritAppendPath() {
        return this.childProjectUrlInheritAppendPath;
    }
    
    public CiManagement getCiManagement() {
        return this.ciManagement;
    }
    
    public List<Contributor> getContributors() {
        if (this.contributors == null) {
            this.contributors = new ArrayList<Contributor>();
        }
        return this.contributors;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public List<Developer> getDevelopers() {
        if (this.developers == null) {
            this.developers = new ArrayList<Developer>();
        }
        return this.developers;
    }
    
    public String getGroupId() {
        return this.groupId;
    }
    
    public String getInceptionYear() {
        return this.inceptionYear;
    }
    
    public IssueManagement getIssueManagement() {
        return this.issueManagement;
    }
    
    public List<License> getLicenses() {
        if (this.licenses == null) {
            this.licenses = new ArrayList<License>();
        }
        return this.licenses;
    }
    
    public List<MailingList> getMailingLists() {
        if (this.mailingLists == null) {
            this.mailingLists = new ArrayList<MailingList>();
        }
        return this.mailingLists;
    }
    
    public String getModelEncoding() {
        return this.modelEncoding;
    }
    
    public String getModelVersion() {
        return this.modelVersion;
    }
    
    public String getName() {
        return this.name;
    }
    
    public Organization getOrganization() {
        return this.organization;
    }
    
    public String getPackaging() {
        return this.packaging;
    }
    
    public Parent getParent() {
        return this.parent;
    }
    
    public Prerequisites getPrerequisites() {
        return this.prerequisites;
    }
    
    public List<Profile> getProfiles() {
        if (this.profiles == null) {
            this.profiles = new ArrayList<Profile>();
        }
        return this.profiles;
    }
    
    public Scm getScm() {
        return this.scm;
    }
    
    public String getUrl() {
        return this.url;
    }
    
    public String getVersion() {
        return this.version;
    }
    
    public void removeContributor(final Contributor contributor) {
        this.getContributors().remove(contributor);
    }
    
    public void removeDeveloper(final Developer developer) {
        this.getDevelopers().remove(developer);
    }
    
    public void removeLicense(final License license) {
        this.getLicenses().remove(license);
    }
    
    public void removeMailingList(final MailingList mailingList) {
        this.getMailingLists().remove(mailingList);
    }
    
    public void removeProfile(final Profile profile) {
        this.getProfiles().remove(profile);
    }
    
    public void setArtifactId(final String artifactId) {
        this.artifactId = artifactId;
    }
    
    public void setBuild(final Build build) {
        this.build = build;
    }
    
    public void setChildProjectUrlInheritAppendPath(final String childProjectUrlInheritAppendPath) {
        this.childProjectUrlInheritAppendPath = childProjectUrlInheritAppendPath;
    }
    
    public void setCiManagement(final CiManagement ciManagement) {
        this.ciManagement = ciManagement;
    }
    
    public void setContributors(final List<Contributor> contributors) {
        this.contributors = contributors;
    }
    
    public void setDescription(final String description) {
        this.description = description;
    }
    
    public void setDevelopers(final List<Developer> developers) {
        this.developers = developers;
    }
    
    public void setGroupId(final String groupId) {
        this.groupId = groupId;
    }
    
    public void setInceptionYear(final String inceptionYear) {
        this.inceptionYear = inceptionYear;
    }
    
    public void setIssueManagement(final IssueManagement issueManagement) {
        this.issueManagement = issueManagement;
    }
    
    public void setLicenses(final List<License> licenses) {
        this.licenses = licenses;
    }
    
    public void setMailingLists(final List<MailingList> mailingLists) {
        this.mailingLists = mailingLists;
    }
    
    public void setModelEncoding(final String modelEncoding) {
        this.modelEncoding = modelEncoding;
    }
    
    public void setModelVersion(final String modelVersion) {
        this.modelVersion = modelVersion;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    public void setOrganization(final Organization organization) {
        this.organization = organization;
    }
    
    public void setPackaging(final String packaging) {
        this.packaging = packaging;
    }
    
    public void setParent(final Parent parent) {
        this.parent = parent;
    }
    
    public void setPrerequisites(final Prerequisites prerequisites) {
        this.prerequisites = prerequisites;
    }
    
    public void setProfiles(final List<Profile> profiles) {
        this.profiles = profiles;
    }
    
    public void setScm(final Scm scm) {
        this.scm = scm;
    }
    
    public void setUrl(final String url) {
        this.url = url;
    }
    
    public void setVersion(final String version) {
        this.version = version;
    }
    
    private void cloneHook(final Model copy) {
        copy.pomFile = this.pomFile;
    }
    
    public File getPomFile() {
        return this.pomFile;
    }
    
    public void setPomFile(final File pomFile) {
        this.pomFile = ((pomFile != null) ? pomFile.getAbsoluteFile() : null);
    }
    
    public File getProjectDirectory() {
        return (this.pomFile != null) ? this.pomFile.getParentFile() : null;
    }
    
    public String getId() {
        final StringBuilder id = new StringBuilder(64);
        id.append((this.getGroupId() == null) ? "[inherited]" : this.getGroupId());
        id.append(":");
        id.append(this.getArtifactId());
        id.append(":");
        id.append(this.getPackaging());
        id.append(":");
        id.append((this.getVersion() == null) ? "[inherited]" : this.getVersion());
        return id.toString();
    }
    
    @Override
    public String toString() {
        return this.getId();
    }
    
    public boolean isChildProjectUrlInheritAppendPath() {
        return this.childProjectUrlInheritAppendPath == null || Boolean.parseBoolean(this.childProjectUrlInheritAppendPath);
    }
    
    public void setChildProjectUrlInheritAppendPath(final boolean childProjectUrlInheritAppendPath) {
        this.childProjectUrlInheritAppendPath = String.valueOf(childProjectUrlInheritAppendPath);
    }
}
