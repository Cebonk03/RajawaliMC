// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class Resource extends FileSet implements Serializable, Cloneable
{
    private String targetPath;
    private String filtering;
    private String mergeId;
    private static int mergeIdCounter;
    
    @Override
    public Resource clone() {
        try {
            final Resource copy = (Resource)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getFiltering() {
        return this.filtering;
    }
    
    public String getMergeId() {
        return this.mergeId;
    }
    
    public String getTargetPath() {
        return this.targetPath;
    }
    
    public void setFiltering(final String filtering) {
        this.filtering = filtering;
    }
    
    public void setMergeId(final String mergeId) {
        this.mergeId = mergeId;
    }
    
    public void setTargetPath(final String targetPath) {
        this.targetPath = targetPath;
    }
    
    public void initMergeId() {
        if (this.getMergeId() == null) {
            this.setMergeId("resource-" + Resource.mergeIdCounter++);
        }
    }
    
    public boolean isFiltering() {
        return this.filtering != null && Boolean.parseBoolean(this.filtering);
    }
    
    public void setFiltering(final boolean filtering) {
        this.filtering = String.valueOf(filtering);
    }
    
    @Override
    public String toString() {
        return "Resource {targetPath: " + this.getTargetPath() + ", filtering: " + this.isFiltering() + ", " + super.toString() + "}";
    }
    
    static {
        Resource.mergeIdCounter = 0;
    }
}
