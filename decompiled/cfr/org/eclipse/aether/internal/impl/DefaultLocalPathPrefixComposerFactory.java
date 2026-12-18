/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.internal.impl.LocalPathPrefixComposer;
import org.eclipse.aether.internal.impl.LocalPathPrefixComposerFactorySupport;

@Singleton
@Named
public final class DefaultLocalPathPrefixComposerFactory
extends LocalPathPrefixComposerFactorySupport {
    private static transient /* synthetic */ String giPZvIlXZA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public LocalPathPrefixComposer createComposer(RepositorySystemSession session) {
        return new DefaultLocalPathPrefixComposer(this.isSplit(session), this.getLocalPrefix(session), this.isSplitLocal(session), this.getRemotePrefix(session), this.isSplitRemote(session), this.isSplitRemoteRepository(session), this.isSplitRemoteRepositoryLast(session), this.getReleasesPrefix(session), this.getSnapshotsPrefix(session));
    }

    private static class DefaultLocalPathPrefixComposer
    extends LocalPathPrefixComposerFactorySupport.LocalPathPrefixComposerSupport {
        private static transient /* synthetic */ String jVSGRzTyvT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private DefaultLocalPathPrefixComposer(boolean split, String localPrefix, boolean splitLocal, String remotePrefix, boolean splitRemote, boolean splitRemoteRepository, boolean splitRemoteRepositoryLast, String releasesPrefix, String snapshotsPrefix) {
            super(split, localPrefix, splitLocal, remotePrefix, splitRemote, splitRemoteRepository, splitRemoteRepositoryLast, releasesPrefix, snapshotsPrefix);
        }
    }
}

