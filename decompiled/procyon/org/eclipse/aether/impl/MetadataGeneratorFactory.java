// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface MetadataGeneratorFactory
{
    MetadataGenerator newInstance(final RepositorySystemSession p0, final InstallRequest p1);
    
    MetadataGenerator newInstance(final RepositorySystemSession p0, final DeployRequest p1);
    
    float getPriority();
}
