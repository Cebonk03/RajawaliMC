// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class Build extends BuildBase implements Serializable, Cloneable
{
    private String sourceDirectory;
    private String scriptSourceDirectory;
    private String testSourceDirectory;
    private String outputDirectory;
    private String testOutputDirectory;
    private List<Extension> extensions;
    
    public void addExtension(final Extension extension) {
        this.getExtensions().add(extension);
    }
    
    @Override
    public Build clone() {
        try {
            final Build copy = (Build)super.clone();
            if (this.extensions != null) {
                copy.extensions = new ArrayList<Extension>();
                for (final Extension item : this.extensions) {
                    copy.extensions.add(item.clone());
                }
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public List<Extension> getExtensions() {
        if (this.extensions == null) {
            this.extensions = new ArrayList<Extension>();
        }
        return this.extensions;
    }
    
    public String getOutputDirectory() {
        return this.outputDirectory;
    }
    
    public String getScriptSourceDirectory() {
        return this.scriptSourceDirectory;
    }
    
    public String getSourceDirectory() {
        return this.sourceDirectory;
    }
    
    public String getTestOutputDirectory() {
        return this.testOutputDirectory;
    }
    
    public String getTestSourceDirectory() {
        return this.testSourceDirectory;
    }
    
    public void removeExtension(final Extension extension) {
        this.getExtensions().remove(extension);
    }
    
    public void setExtensions(final List<Extension> extensions) {
        this.extensions = extensions;
    }
    
    public void setOutputDirectory(final String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }
    
    public void setScriptSourceDirectory(final String scriptSourceDirectory) {
        this.scriptSourceDirectory = scriptSourceDirectory;
    }
    
    public void setSourceDirectory(final String sourceDirectory) {
        this.sourceDirectory = sourceDirectory;
    }
    
    public void setTestOutputDirectory(final String testOutputDirectory) {
        this.testOutputDirectory = testOutputDirectory;
    }
    
    public void setTestSourceDirectory(final String testSourceDirectory) {
        this.testSourceDirectory = testSourceDirectory;
    }
    
    @Override
    public String toString() {
        return "Build {" + super.toString() + "}";
    }
}
