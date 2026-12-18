// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Iterator;
import java.util.TreeSet;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;

public class GAVNameMapper implements NameMapper
{
    private final boolean fileSystemFriendly;
    private final String artifactPrefix;
    private final String artifactSuffix;
    private final String metadataPrefix;
    private final String metadataSuffix;
    private final String fieldSeparator;
    
    public GAVNameMapper(final boolean fileSystemFriendly, final String artifactPrefix, final String artifactSuffix, final String metadataPrefix, final String metadataSuffix, final String fieldSeparator) {
        this.fileSystemFriendly = fileSystemFriendly;
        this.artifactPrefix = Objects.requireNonNull(artifactPrefix);
        this.artifactSuffix = Objects.requireNonNull(artifactSuffix);
        this.metadataPrefix = Objects.requireNonNull(metadataPrefix);
        this.metadataSuffix = Objects.requireNonNull(metadataSuffix);
        this.fieldSeparator = Objects.requireNonNull(fieldSeparator);
    }
    
    @Override
    public boolean isFileSystemFriendly() {
        return this.fileSystemFriendly;
    }
    
    @Override
    public Collection<String> nameLocks(final RepositorySystemSession session, final Collection<? extends Artifact> artifacts, final Collection<? extends Metadata> metadatas) {
        final TreeSet<String> keys = new TreeSet<String>();
        if (artifacts != null) {
            for (final Artifact artifact : artifacts) {
                keys.add(this.getArtifactName(artifact));
            }
        }
        if (metadatas != null) {
            for (final Metadata metadata : metadatas) {
                keys.add(this.getMetadataName(metadata));
            }
        }
        return keys;
    }
    
    private String getArtifactName(final Artifact artifact) {
        return this.artifactPrefix + artifact.getGroupId() + this.fieldSeparator + artifact.getArtifactId() + this.fieldSeparator + artifact.getBaseVersion() + this.artifactSuffix;
    }
    
    private String getMetadataName(final Metadata metadata) {
        String name = this.metadataPrefix;
        if (!metadata.getGroupId().isEmpty()) {
            name += metadata.getGroupId();
            if (!metadata.getArtifactId().isEmpty()) {
                name = name + this.fieldSeparator + metadata.getArtifactId();
                if (!metadata.getVersion().isEmpty()) {
                    name = name + this.fieldSeparator + metadata.getVersion();
                }
            }
        }
        return name + this.metadataSuffix;
    }
    
    public static NameMapper gav() {
        return new GAVNameMapper(false, "artifact:", "", "metadata:", "", ":");
    }
    
    public static NameMapper fileGav() {
        return new GAVNameMapper(true, "artifact~", ".lock", "metadata~", ".lock", "~");
    }
}
