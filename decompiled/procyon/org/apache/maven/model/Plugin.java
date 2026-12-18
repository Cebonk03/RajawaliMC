// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.LinkedHashMap;
import java.util.Iterator;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.io.Serializable;

public class Plugin extends ConfigurationContainer implements Serializable, Cloneable
{
    private String groupId;
    private String artifactId;
    private String version;
    private String extensions;
    private List<PluginExecution> executions;
    private List<Dependency> dependencies;
    private Object goals;
    private Map<String, PluginExecution> executionMap;
    
    public Plugin() {
        this.groupId = "org.apache.maven.plugins";
        this.executionMap = null;
    }
    
    public void addDependency(final Dependency dependency) {
        this.getDependencies().add(dependency);
    }
    
    public void addExecution(final PluginExecution pluginExecution) {
        this.getExecutions().add(pluginExecution);
    }
    
    @Override
    public Plugin clone() {
        try {
            final Plugin copy = (Plugin)super.clone();
            if (this.executions != null) {
                copy.executions = new ArrayList<PluginExecution>();
                for (final PluginExecution item : this.executions) {
                    copy.executions.add(item.clone());
                }
            }
            if (this.dependencies != null) {
                copy.dependencies = new ArrayList<Dependency>();
                for (final Dependency item2 : this.dependencies) {
                    copy.dependencies.add(item2.clone());
                }
            }
            if (this.goals != null) {
                copy.goals = new Xpp3Dom((Xpp3Dom)this.goals);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getArtifactId() {
        return this.artifactId;
    }
    
    public List<Dependency> getDependencies() {
        if (this.dependencies == null) {
            this.dependencies = new ArrayList<Dependency>();
        }
        return this.dependencies;
    }
    
    public List<PluginExecution> getExecutions() {
        if (this.executions == null) {
            this.executions = new ArrayList<PluginExecution>();
        }
        return this.executions;
    }
    
    public String getExtensions() {
        return this.extensions;
    }
    
    public Object getGoals() {
        return this.goals;
    }
    
    public String getGroupId() {
        return this.groupId;
    }
    
    public String getVersion() {
        return this.version;
    }
    
    public void removeDependency(final Dependency dependency) {
        this.getDependencies().remove(dependency);
    }
    
    public void removeExecution(final PluginExecution pluginExecution) {
        this.getExecutions().remove(pluginExecution);
    }
    
    public void setArtifactId(final String artifactId) {
        this.artifactId = artifactId;
    }
    
    public void setDependencies(final List<Dependency> dependencies) {
        this.dependencies = dependencies;
    }
    
    public void setExecutions(final List<PluginExecution> executions) {
        this.executions = executions;
    }
    
    public void setExtensions(final String extensions) {
        this.extensions = extensions;
    }
    
    public void setGoals(final Object goals) {
        this.goals = goals;
    }
    
    public void setGroupId(final String groupId) {
        this.groupId = groupId;
    }
    
    public void setVersion(final String version) {
        this.version = version;
    }
    
    public boolean isExtensions() {
        return this.extensions != null && Boolean.parseBoolean(this.extensions);
    }
    
    public void setExtensions(final boolean extensions) {
        this.extensions = String.valueOf(extensions);
    }
    
    public void flushExecutionMap() {
        this.executionMap = null;
    }
    
    public Map<String, PluginExecution> getExecutionsAsMap() {
        if (this.executionMap == null) {
            this.executionMap = new LinkedHashMap<String, PluginExecution>();
            if (this.getExecutions() != null) {
                for (final PluginExecution exec : this.getExecutions()) {
                    if (this.executionMap.containsKey(exec.getId())) {
                        throw new IllegalStateException("You cannot have two plugin executions with the same (or missing) <id/> elements.\nOffending execution\n\nId: '" + exec.getId() + "'\nPlugin:'" + this.getKey() + "'\n\n");
                    }
                    this.executionMap.put(exec.getId(), exec);
                }
            }
        }
        return this.executionMap;
    }
    
    public String getId() {
        final StringBuilder id = new StringBuilder(128);
        id.append((this.getGroupId() == null) ? "[unknown-group-id]" : this.getGroupId());
        id.append(":");
        id.append((this.getArtifactId() == null) ? "[unknown-artifact-id]" : this.getArtifactId());
        id.append(":");
        id.append((this.getVersion() == null) ? "[unknown-version]" : this.getVersion());
        return id.toString();
    }
    
    public String getKey() {
        return constructKey(this.groupId, this.artifactId);
    }
    
    public static String constructKey(final String groupId, final String artifactId) {
        return groupId + ":" + artifactId;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof Plugin) {
            final Plugin otherPlugin = (Plugin)other;
            return this.getKey().equals(otherPlugin.getKey());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.getKey().hashCode();
    }
    
    @Override
    public String toString() {
        return "Plugin [" + this.getKey() + "]";
    }
}
