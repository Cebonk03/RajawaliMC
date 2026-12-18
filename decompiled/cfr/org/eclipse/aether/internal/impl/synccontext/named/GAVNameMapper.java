/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collection;
import java.util.Objects;
import java.util.TreeSet;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.internal.impl.synccontext.named.NameMapper;
import org.eclipse.aether.metadata.Metadata;

public class GAVNameMapper
implements NameMapper {
    private final boolean fileSystemFriendly;
    private final String artifactPrefix;
    private final String artifactSuffix;
    private final String metadataPrefix;
    private final String metadataSuffix;
    private final String fieldSeparator;
    private static transient /* synthetic */ String lbKwBrQITX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public GAVNameMapper(boolean fileSystemFriendly, String artifactPrefix, String artifactSuffix, String metadataPrefix, String metadataSuffix, String fieldSeparator) {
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
    public Collection<String> nameLocks(RepositorySystemSession session, Collection<? extends Artifact> artifacts, Collection<? extends Metadata> metadatas) {
        TreeSet<String> keys = new TreeSet<String>();
        if (artifacts != null) {
            for (Artifact artifact : artifacts) {
                keys.add(this.getArtifactName(artifact));
            }
        }
        if (metadatas != null) {
            for (Metadata metadata : metadatas) {
                keys.add(this.getMetadataName(metadata));
            }
        }
        return keys;
    }

    private String getArtifactName(Artifact artifact) {
        return this.artifactPrefix + artifact.getGroupId() + this.fieldSeparator + artifact.getArtifactId() + this.fieldSeparator + artifact.getBaseVersion() + this.artifactSuffix;
    }

    private String getMetadataName(Metadata metadata) {
        String name = this.metadataPrefix;
        if (!metadata.getGroupId().isEmpty()) {
            name = name + metadata.getGroupId();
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

