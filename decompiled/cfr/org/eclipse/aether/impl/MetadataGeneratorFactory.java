/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.impl.MetadataGenerator;
import org.eclipse.aether.installation.InstallRequest;

public interface MetadataGeneratorFactory {
    public MetadataGenerator newInstance(RepositorySystemSession var1, InstallRequest var2);

    public MetadataGenerator newInstance(RepositorySystemSession var1, DeployRequest var2);

    public float getPriority();
}

