// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class Repository extends RepositoryBase implements Serializable, Cloneable
{
    private RepositoryPolicy releases;
    private RepositoryPolicy snapshots;
    
    @Override
    public Repository clone() {
        try {
            final Repository copy = (Repository)super.clone();
            if (this.releases != null) {
                copy.releases = this.releases.clone();
            }
            if (this.snapshots != null) {
                copy.snapshots = this.snapshots.clone();
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public RepositoryPolicy getReleases() {
        return this.releases;
    }
    
    public RepositoryPolicy getSnapshots() {
        return this.snapshots;
    }
    
    public void setReleases(final RepositoryPolicy releases) {
        this.releases = releases;
    }
    
    public void setSnapshots(final RepositoryPolicy snapshots) {
        this.snapshots = snapshots;
    }
}
