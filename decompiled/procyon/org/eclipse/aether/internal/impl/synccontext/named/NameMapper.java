// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.artifact.Artifact;
import java.util.Collection;
import org.eclipse.aether.RepositorySystemSession;

public interface NameMapper
{
    boolean isFileSystemFriendly();
    
    Collection<String> nameLocks(final RepositorySystemSession p0, final Collection<? extends Artifact> p1, final Collection<? extends Metadata> p2);
}
