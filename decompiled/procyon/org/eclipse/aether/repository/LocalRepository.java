// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.repository;

import java.util.Objects;
import java.io.File;

public final class LocalRepository implements ArtifactRepository
{
    private final File basedir;
    private final String type;
    
    public LocalRepository(final String basedir) {
        this((basedir != null) ? new File(basedir) : null, "");
    }
    
    public LocalRepository(final File basedir) {
        this(basedir, "");
    }
    
    public LocalRepository(final File basedir, final String type) {
        this.basedir = basedir;
        this.type = ((type != null) ? type : "");
    }
    
    @Override
    public String getContentType() {
        return this.type;
    }
    
    @Override
    public String getId() {
        return "local";
    }
    
    public File getBasedir() {
        return this.basedir;
    }
    
    @Override
    public String toString() {
        return this.getBasedir() + " (" + this.getContentType() + ")";
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final LocalRepository that = (LocalRepository)obj;
        return Objects.equals(this.basedir, that.basedir) && Objects.equals(this.type, that.type);
    }
    
    @Override
    public int hashCode() {
        int hash = 17;
        hash = hash * 31 + hash(this.basedir);
        hash = hash * 31 + hash(this.type);
        return hash;
    }
    
    private static int hash(final Object obj) {
        return (obj != null) ? obj.hashCode() : 0;
    }
}
