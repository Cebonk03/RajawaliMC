// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.graph;

import java.util.Map;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.version.VersionConstraint;
import java.util.Collection;
import org.eclipse.aether.artifact.Artifact;
import java.util.List;

public interface DependencyNode
{
    public static final int MANAGED_VERSION = 1;
    public static final int MANAGED_SCOPE = 2;
    public static final int MANAGED_OPTIONAL = 4;
    public static final int MANAGED_PROPERTIES = 8;
    public static final int MANAGED_EXCLUSIONS = 16;
    
    List<DependencyNode> getChildren();
    
    void setChildren(final List<DependencyNode> p0);
    
    Dependency getDependency();
    
    Artifact getArtifact();
    
    void setArtifact(final Artifact p0);
    
    List<? extends Artifact> getRelocations();
    
    Collection<? extends Artifact> getAliases();
    
    VersionConstraint getVersionConstraint();
    
    Version getVersion();
    
    void setScope(final String p0);
    
    void setOptional(final Boolean p0);
    
    int getManagedBits();
    
    List<RemoteRepository> getRepositories();
    
    String getRequestContext();
    
    void setRequestContext(final String p0);
    
    Map<?, ?> getData();
    
    void setData(final Map<Object, Object> p0);
    
    void setData(final Object p0, final Object p1);
    
    boolean accept(final DependencyVisitor p0);
}
