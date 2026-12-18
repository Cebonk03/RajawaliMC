// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named
public final class DefaultLocalPathPrefixComposerFactory extends LocalPathPrefixComposerFactorySupport
{
    @Override
    public LocalPathPrefixComposer createComposer(final RepositorySystemSession session) {
        return new DefaultLocalPathPrefixComposer(this.isSplit(session), this.getLocalPrefix(session), this.isSplitLocal(session), this.getRemotePrefix(session), this.isSplitRemote(session), this.isSplitRemoteRepository(session), this.isSplitRemoteRepositoryLast(session), this.getReleasesPrefix(session), this.getSnapshotsPrefix(session), null);
    }
    
    private static class DefaultLocalPathPrefixComposer extends LocalPathPrefixComposerSupport
    {
        private DefaultLocalPathPrefixComposer(final boolean split, final String localPrefix, final boolean splitLocal, final String remotePrefix, final boolean splitRemote, final boolean splitRemoteRepository, final boolean splitRemoteRepositoryLast, final String releasesPrefix, final String snapshotsPrefix) {
            super(split, localPrefix, splitLocal, remotePrefix, splitRemote, splitRemoteRepository, splitRemoteRepositoryLast, releasesPrefix, snapshotsPrefix);
        }
    }
}
