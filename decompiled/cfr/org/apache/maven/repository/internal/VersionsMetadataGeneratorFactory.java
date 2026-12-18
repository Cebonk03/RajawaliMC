/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.repository.internal;

import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.repository.internal.VersionsMetadataGenerator;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.impl.MetadataGenerator;
import org.eclipse.aether.impl.MetadataGeneratorFactory;
import org.eclipse.aether.installation.InstallRequest;

@Named(value="versions")
@Singleton
public class VersionsMetadataGeneratorFactory
implements MetadataGeneratorFactory {
    public static final String NAME = "versions";
    private static transient /* synthetic */ String fumMOjnTGc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public MetadataGenerator newInstance(RepositorySystemSession session, InstallRequest request) {
        return new VersionsMetadataGenerator(session, request);
    }

    @Override
    public MetadataGenerator newInstance(RepositorySystemSession session, DeployRequest request) {
        return new VersionsMetadataGenerator(session, request);
    }

    @Override
    public float getPriority() {
        return 20.0f;
    }
}

