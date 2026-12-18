// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import java.util.List;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.RepositorySystemSession;

public interface DependencyCollectionContext
{
    RepositorySystemSession getSession();
    
    Artifact getArtifact();
    
    Dependency getDependency();
    
    List<Dependency> getManagedDependencies();
}
