// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class Developer extends Contributor implements Serializable, Cloneable
{
    private String id;
    
    @Override
    public Developer clone() {
        try {
            final Developer copy = (Developer)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getId() {
        return this.id;
    }
    
    public void setId(final String id) {
        this.id = id;
    }
    
    @Override
    public String toString() {
        return "Developer {id=" + this.id + ", " + super.toString() + "}";
    }
}
