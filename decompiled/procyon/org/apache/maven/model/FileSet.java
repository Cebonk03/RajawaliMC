// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class FileSet extends PatternSet implements Serializable, Cloneable
{
    private String directory;
    
    @Override
    public FileSet clone() {
        try {
            final FileSet copy = (FileSet)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getDirectory() {
        return this.directory;
    }
    
    public void setDirectory(final String directory) {
        this.directory = directory;
    }
    
    @Override
    public String toString() {
        return "FileSet {directory: " + this.getDirectory() + ", " + super.toString() + "}";
    }
}
