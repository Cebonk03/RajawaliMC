// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.resolution;

import org.apache.maven.model.Repository;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Parent;
import org.apache.maven.model.building.ModelSource;

public interface ModelResolver
{
    ModelSource resolveModel(final String p0, final String p1, final String p2) throws UnresolvableModelException;
    
    ModelSource resolveModel(final Parent p0) throws UnresolvableModelException;
    
    ModelSource resolveModel(final Dependency p0) throws UnresolvableModelException;
    
    void addRepository(final Repository p0) throws InvalidRepositoryException;
    
    void addRepository(final Repository p0, final boolean p1) throws InvalidRepositoryException;
    
    ModelResolver newCopy();
}
