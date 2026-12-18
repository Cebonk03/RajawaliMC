// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.RepositorySystemSession;

public abstract class LocalPathPrefixComposerFactorySupport implements LocalPathPrefixComposerFactory
{
    protected static final String CONF_PROP_SPLIT = "aether.enhancedLocalRepository.split";
    protected static final boolean DEFAULT_SPLIT = false;
    protected static final String CONF_PROP_LOCAL_PREFIX = "aether.enhancedLocalRepository.localPrefix";
    protected static final String DEFAULT_LOCAL_PREFIX = "installed";
    protected static final String CONF_PROP_SPLIT_LOCAL = "aether.enhancedLocalRepository.splitLocal";
    protected static final boolean DEFAULT_SPLIT_LOCAL = false;
    protected static final String CONF_PROP_REMOTE_PREFIX = "aether.enhancedLocalRepository.remotePrefix";
    protected static final String DEFAULT_REMOTE_PREFIX = "cached";
    protected static final String CONF_PROP_SPLIT_REMOTE = "aether.enhancedLocalRepository.splitRemote";
    protected static final boolean DEFAULT_SPLIT_REMOTE = false;
    protected static final String CONF_PROP_SPLIT_REMOTE_REPOSITORY = "aether.enhancedLocalRepository.splitRemoteRepository";
    protected static final boolean DEFAULT_SPLIT_REMOTE_REPOSITORY = false;
    protected static final String CONF_PROP_SPLIT_REMOTE_REPOSITORY_LAST = "aether.enhancedLocalRepository.splitRemoteRepositoryLast";
    protected static final boolean DEFAULT_SPLIT_REMOTE_REPOSITORY_LAST = false;
    protected static final String CONF_PROP_RELEASES_PREFIX = "aether.enhancedLocalRepository.releasesPrefix";
    protected static final String DEFAULT_RELEASES_PREFIX = "releases";
    protected static final String CONF_PROP_SNAPSHOTS_PREFIX = "aether.enhancedLocalRepository.snapshotsPrefix";
    protected static final String DEFAULT_SNAPSHOTS_PREFIX = "snapshots";
    
    protected boolean isSplit(final RepositorySystemSession session) {
        return ConfigUtils.getBoolean(session, false, "aether.enhancedLocalRepository.split");
    }
    
    protected String getLocalPrefix(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, "installed", "aether.enhancedLocalRepository.localPrefix");
    }
    
    protected boolean isSplitLocal(final RepositorySystemSession session) {
        return ConfigUtils.getBoolean(session, false, "aether.enhancedLocalRepository.splitLocal");
    }
    
    protected String getRemotePrefix(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, "cached", "aether.enhancedLocalRepository.remotePrefix");
    }
    
    protected boolean isSplitRemote(final RepositorySystemSession session) {
        return ConfigUtils.getBoolean(session, false, "aether.enhancedLocalRepository.splitRemote");
    }
    
    protected boolean isSplitRemoteRepository(final RepositorySystemSession session) {
        return ConfigUtils.getBoolean(session, false, "aether.enhancedLocalRepository.splitRemoteRepository");
    }
    
    protected boolean isSplitRemoteRepositoryLast(final RepositorySystemSession session) {
        return ConfigUtils.getBoolean(session, false, "aether.enhancedLocalRepository.splitRemoteRepositoryLast");
    }
    
    protected String getReleasesPrefix(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, "releases", "aether.enhancedLocalRepository.releasesPrefix");
    }
    
    protected String getSnapshotsPrefix(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, "snapshots", "aether.enhancedLocalRepository.snapshotsPrefix");
    }
    
    protected abstract static class LocalPathPrefixComposerSupport implements LocalPathPrefixComposer
    {
        protected final boolean split;
        protected final String localPrefix;
        protected final boolean splitLocal;
        protected final String remotePrefix;
        protected final boolean splitRemote;
        protected final boolean splitRemoteRepository;
        protected final boolean splitRemoteRepositoryLast;
        protected final String releasesPrefix;
        protected final String snapshotsPrefix;
        
        protected LocalPathPrefixComposerSupport(final boolean split, final String localPrefix, final boolean splitLocal, final String remotePrefix, final boolean splitRemote, final boolean splitRemoteRepository, final boolean splitRemoteRepositoryLast, final String releasesPrefix, final String snapshotsPrefix) {
            this.split = split;
            this.localPrefix = localPrefix;
            this.splitLocal = splitLocal;
            this.remotePrefix = remotePrefix;
            this.splitRemote = splitRemote;
            this.splitRemoteRepository = splitRemoteRepository;
            this.splitRemoteRepositoryLast = splitRemoteRepositoryLast;
            this.releasesPrefix = releasesPrefix;
            this.snapshotsPrefix = snapshotsPrefix;
        }
        
        @Override
        public String getPathPrefixForLocalArtifact(final Artifact artifact) {
            if (!this.split) {
                return null;
            }
            String result = this.localPrefix;
            if (this.splitLocal) {
                result = result + "/" + (artifact.isSnapshot() ? this.snapshotsPrefix : this.releasesPrefix);
            }
            return result;
        }
        
        @Override
        public String getPathPrefixForRemoteArtifact(final Artifact artifact, final RemoteRepository repository) {
            if (!this.split) {
                return null;
            }
            String result = this.remotePrefix;
            if (!this.splitRemoteRepositoryLast && this.splitRemoteRepository) {
                result = result + "/" + repository.getId();
            }
            if (this.splitRemote) {
                result = result + "/" + (artifact.isSnapshot() ? this.snapshotsPrefix : this.releasesPrefix);
            }
            if (this.splitRemoteRepositoryLast && this.splitRemoteRepository) {
                result = result + "/" + repository.getId();
            }
            return result;
        }
        
        @Override
        public String getPathPrefixForLocalMetadata(final Metadata metadata) {
            if (!this.split) {
                return null;
            }
            String result = this.localPrefix;
            if (this.splitLocal) {
                result = result + "/" + (this.isSnapshot(metadata) ? this.snapshotsPrefix : this.releasesPrefix);
            }
            return result;
        }
        
        @Override
        public String getPathPrefixForRemoteMetadata(final Metadata metadata, final RemoteRepository repository) {
            if (!this.split) {
                return null;
            }
            String result = this.remotePrefix;
            if (!this.splitRemoteRepositoryLast && this.splitRemoteRepository) {
                result = result + "/" + repository.getId();
            }
            if (this.splitRemote) {
                result = result + "/" + (this.isSnapshot(metadata) ? this.snapshotsPrefix : this.releasesPrefix);
            }
            if (this.splitRemoteRepositoryLast && this.splitRemoteRepository) {
                result = result + "/" + repository.getId();
            }
            return result;
        }
        
        protected boolean isSnapshot(final Metadata metadata) {
            return !metadata.getVersion().isEmpty() && metadata.getVersion().endsWith("-SNAPSHOT");
        }
    }
}
