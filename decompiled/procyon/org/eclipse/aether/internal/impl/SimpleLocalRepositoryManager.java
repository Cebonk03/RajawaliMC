// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.repository.LocalMetadataRegistration;
import org.eclipse.aether.repository.LocalMetadataResult;
import org.eclipse.aether.repository.LocalMetadataRequest;
import org.eclipse.aether.repository.LocalArtifactRegistration;
import org.eclipse.aether.repository.LocalArtifactResult;
import org.eclipse.aether.repository.LocalArtifactRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Iterator;
import java.util.SortedSet;
import org.eclipse.aether.util.StringDigestUtil;
import java.util.TreeSet;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;
import java.util.Objects;
import java.io.File;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;

class SimpleLocalRepositoryManager implements LocalRepositoryManager
{
    private final LocalRepository repository;
    private final LocalPathComposer localPathComposer;
    
    SimpleLocalRepositoryManager(final File basedir, final String type, final LocalPathComposer localPathComposer) {
        Objects.requireNonNull(basedir, "base directory cannot be null");
        this.repository = new LocalRepository(basedir.getAbsoluteFile(), type);
        this.localPathComposer = Objects.requireNonNull(localPathComposer);
    }
    
    @Override
    public LocalRepository getRepository() {
        return this.repository;
    }
    
    @Override
    public String getPathForLocalArtifact(final Artifact artifact) {
        Objects.requireNonNull(artifact, "artifact cannot be null");
        return this.localPathComposer.getPathForArtifact(artifact, true);
    }
    
    @Override
    public String getPathForRemoteArtifact(final Artifact artifact, final RemoteRepository repository, final String context) {
        Objects.requireNonNull(artifact, "artifact cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        return this.localPathComposer.getPathForArtifact(artifact, false);
    }
    
    @Override
    public String getPathForLocalMetadata(final Metadata metadata) {
        Objects.requireNonNull(metadata, "metadata cannot be null");
        return this.localPathComposer.getPathForMetadata(metadata, "local");
    }
    
    @Override
    public String getPathForRemoteMetadata(final Metadata metadata, final RemoteRepository repository, final String context) {
        Objects.requireNonNull(metadata, "metadata cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        return this.localPathComposer.getPathForMetadata(metadata, this.getRepositoryKey(repository, context));
    }
    
    protected String getRepositoryKey(final RemoteRepository repository, final String context) {
        String key;
        if (repository.isRepositoryManager()) {
            final StringBuilder buffer = new StringBuilder(128);
            buffer.append(repository.getId());
            buffer.append('-');
            final SortedSet<String> subKeys = new TreeSet<String>();
            for (final RemoteRepository mirroredRepo : repository.getMirroredRepositories()) {
                subKeys.add(mirroredRepo.getId());
            }
            final StringDigestUtil sha1 = StringDigestUtil.sha1();
            sha1.update(context);
            for (final String subKey : subKeys) {
                sha1.update(subKey);
            }
            buffer.append(sha1.digest());
            key = buffer.toString();
        }
        else {
            key = repository.getId();
        }
        return key;
    }
    
    @Override
    public LocalArtifactResult find(final RepositorySystemSession session, final LocalArtifactRequest request) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        final Artifact artifact = request.getArtifact();
        final LocalArtifactResult result = new LocalArtifactResult(request);
        if (Objects.equals(artifact.getVersion(), artifact.getBaseVersion())) {
            final String path = this.getPathForLocalArtifact(artifact);
            final File file = new File(this.getRepository().getBasedir(), path);
            if (file.isFile()) {
                result.setFile(file);
                result.setAvailable(true);
            }
        }
        if (!result.isAvailable()) {
            for (final RemoteRepository repository : request.getRepositories()) {
                final String path = this.getPathForRemoteArtifact(artifact, repository, request.getContext());
                final File file = new File(this.getRepository().getBasedir(), path);
                if (file.isFile()) {
                    result.setFile(file);
                    result.setAvailable(true);
                    break;
                }
            }
        }
        return result;
    }
    
    @Override
    public void add(final RepositorySystemSession session, final LocalArtifactRegistration request) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
    }
    
    @Override
    public LocalMetadataResult find(final RepositorySystemSession session, final LocalMetadataRequest request) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        final LocalMetadataResult result = new LocalMetadataResult(request);
        final Metadata metadata = request.getMetadata();
        final String context = request.getContext();
        final RemoteRepository remote = request.getRepository();
        String path;
        if (remote != null) {
            path = this.getPathForRemoteMetadata(metadata, remote, context);
        }
        else {
            path = this.getPathForLocalMetadata(metadata);
        }
        final File file = new File(this.getRepository().getBasedir(), path);
        if (file.isFile()) {
            result.setFile(file);
        }
        return result;
    }
    
    @Override
    public void add(final RepositorySystemSession session, final LocalMetadataRegistration request) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getRepository());
    }
}
