// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class DeploymentRepository extends Repository implements Serializable, Cloneable
{
    private boolean uniqueVersion;
    
    public DeploymentRepository() {
        this.uniqueVersion = true;
    }
    
    @Override
    public DeploymentRepository clone() {
        try {
            final DeploymentRepository copy = (DeploymentRepository)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public boolean isUniqueVersion() {
        return this.uniqueVersion;
    }
    
    public void setUniqueVersion(final boolean uniqueVersion) {
        this.uniqueVersion = uniqueVersion;
    }
}
