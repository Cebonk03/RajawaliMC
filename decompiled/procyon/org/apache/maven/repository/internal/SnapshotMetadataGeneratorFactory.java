// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.impl.MetadataGenerator;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Singleton;
import javax.inject.Named;
import org.eclipse.aether.impl.MetadataGeneratorFactory;

@Named("snapshot")
@Singleton
public class SnapshotMetadataGeneratorFactory implements MetadataGeneratorFactory
{
    public static final String NAME = "snapshot";
    
    @Override
    public MetadataGenerator newInstance(final RepositorySystemSession session, final InstallRequest request) {
        return (MetadataGenerator)new LocalSnapshotMetadataGenerator(session, request);
    }
    
    @Override
    public MetadataGenerator newInstance(final RepositorySystemSession session, final DeployRequest request) {
        return (MetadataGenerator)new RemoteSnapshotMetadataGenerator(session, request);
    }
    
    @Override
    public float getPriority() {
        return 30.0f;
    }
}
