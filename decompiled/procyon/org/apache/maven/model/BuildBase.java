// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class BuildBase extends PluginConfiguration implements Serializable, Cloneable
{
    private String defaultGoal;
    private List<Resource> resources;
    private List<Resource> testResources;
    private String directory;
    private String finalName;
    private List<String> filters;
    
    public void addFilter(final String string) {
        this.getFilters().add(string);
    }
    
    public void addResource(final Resource resource) {
        this.getResources().add(resource);
    }
    
    public void addTestResource(final Resource resource) {
        this.getTestResources().add(resource);
    }
    
    @Override
    public BuildBase clone() {
        try {
            final BuildBase copy = (BuildBase)super.clone();
            if (this.resources != null) {
                copy.resources = new ArrayList<Resource>();
                for (final Resource item : this.resources) {
                    copy.resources.add(item.clone());
                }
            }
            if (this.testResources != null) {
                copy.testResources = new ArrayList<Resource>();
                for (final Resource item : this.testResources) {
                    copy.testResources.add(item.clone());
                }
            }
            if (this.filters != null) {
                (copy.filters = new ArrayList<String>()).addAll(this.filters);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getDefaultGoal() {
        return this.defaultGoal;
    }
    
    public String getDirectory() {
        return this.directory;
    }
    
    public List<String> getFilters() {
        if (this.filters == null) {
            this.filters = new ArrayList<String>();
        }
        return this.filters;
    }
    
    public String getFinalName() {
        return this.finalName;
    }
    
    public List<Resource> getResources() {
        if (this.resources == null) {
            this.resources = new ArrayList<Resource>();
        }
        return this.resources;
    }
    
    public List<Resource> getTestResources() {
        if (this.testResources == null) {
            this.testResources = new ArrayList<Resource>();
        }
        return this.testResources;
    }
    
    public void removeFilter(final String string) {
        this.getFilters().remove(string);
    }
    
    public void removeResource(final Resource resource) {
        this.getResources().remove(resource);
    }
    
    public void removeTestResource(final Resource resource) {
        this.getTestResources().remove(resource);
    }
    
    public void setDefaultGoal(final String defaultGoal) {
        this.defaultGoal = defaultGoal;
    }
    
    public void setDirectory(final String directory) {
        this.directory = directory;
    }
    
    public void setFilters(final List<String> filters) {
        this.filters = filters;
    }
    
    public void setFinalName(final String finalName) {
        this.finalName = finalName;
    }
    
    public void setResources(final List<Resource> resources) {
        this.resources = resources;
    }
    
    public void setTestResources(final List<Resource> testResources) {
        this.testResources = testResources;
    }
    
    @Override
    public String toString() {
        return "BuildBase {" + super.toString() + "}";
    }
}
