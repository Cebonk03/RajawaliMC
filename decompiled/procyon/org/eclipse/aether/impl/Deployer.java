// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.deployment.DeploymentException;
import org.eclipse.aether.deployment.DeployResult;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface Deployer
{
    DeployResult deploy(final RepositorySystemSession p0, final DeployRequest p1) throws DeploymentException;
}
