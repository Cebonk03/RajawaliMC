// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class InputSource implements Serializable, Cloneable
{
    private String modelId;
    private String location;
    
    public InputSource clone() {
        try {
            final InputSource copy = (InputSource)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getLocation() {
        return this.location;
    }
    
    public String getModelId() {
        return this.modelId;
    }
    
    public void setLocation(final String location) {
        this.location = location;
    }
    
    public void setModelId(final String modelId) {
        this.modelId = modelId;
    }
    
    @Override
    public String toString() {
        return this.getModelId() + " " + this.getLocation();
    }
}
