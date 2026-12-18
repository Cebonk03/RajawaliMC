/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collection;
import java.util.Collections;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.internal.impl.synccontext.named.NameMapper;
import org.eclipse.aether.metadata.Metadata;

public class StaticNameMapper
implements NameMapper {
    private static transient /* synthetic */ String QRZnGCzSsg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean isFileSystemFriendly() {
        return true;
    }

    @Override
    public Collection<String> nameLocks(RepositorySystemSession session, Collection<? extends Artifact> artifacts, Collection<? extends Metadata> metadatas) {
        if (artifacts != null && !artifacts.isEmpty()) {
            return Collections.singletonList("static-artifact");
        }
        if (metadatas != null && !metadatas.isEmpty()) {
            return Collections.singletonList("static-metadata");
        }
        return Collections.emptyList();
    }
}

