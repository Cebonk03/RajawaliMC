// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class Profile extends ModelBase implements Serializable, Cloneable
{
    private String id;
    private Activation activation;
    private BuildBase build;
    public static final String SOURCE_POM = "pom";
    public static final String SOURCE_SETTINGS = "settings.xml";
    private String source;
    
    public Profile() {
        this.id = "default";
        this.source = "pom";
    }
    
    @Override
    public Profile clone() {
        try {
            final Profile copy = (Profile)super.clone();
            if (this.activation != null) {
                copy.activation = this.activation.clone();
            }
            if (this.build != null) {
                copy.build = this.build.clone();
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public Activation getActivation() {
        return this.activation;
    }
    
    public BuildBase getBuild() {
        return this.build;
    }
    
    public String getId() {
        return this.id;
    }
    
    public void setActivation(final Activation activation) {
        this.activation = activation;
    }
    
    public void setBuild(final BuildBase build) {
        this.build = build;
    }
    
    public void setId(final String id) {
        this.id = id;
    }
    
    public void setSource(final String source) {
        this.source = source;
    }
    
    public String getSource() {
        return this.source;
    }
    
    @Override
    public String toString() {
        return "Profile {id: " + this.getId() + ", source: " + this.getSource() + "}";
    }
}
