// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Collections;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;

public class StaticNameMapper implements NameMapper
{
    @Override
    public boolean isFileSystemFriendly() {
        return true;
    }
    
    @Override
    public Collection<String> nameLocks(final RepositorySystemSession session, final Collection<? extends Artifact> artifacts, final Collection<? extends Metadata> metadatas) {
        if (artifacts != null && !artifacts.isEmpty()) {
            return Collections.singletonList("static-artifact");
        }
        if (metadatas != null && !metadatas.isEmpty()) {
            return Collections.singletonList("static-metadata");
        }
        return (Collection<String>)Collections.emptyList();
    }
}
