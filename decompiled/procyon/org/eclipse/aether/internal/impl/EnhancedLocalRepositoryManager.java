// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Collection;
import java.util.Collections;
import org.eclipse.aether.repository.LocalArtifactRegistration;
import java.util.Properties;
import java.util.Iterator;
import org.eclipse.aether.repository.LocalArtifactResult;
import org.eclipse.aether.repository.LocalArtifactRequest;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.artifact.Artifact;
import java.util.Objects;
import java.io.File;

class EnhancedLocalRepositoryManager extends SimpleLocalRepositoryManager
{
    private static final String LOCAL_REPO_ID = "";
    private final String trackingFilename;
    private final TrackingFileManager trackingFileManager;
    private final LocalPathPrefixComposer localPathPrefixComposer;
    
    EnhancedLocalRepositoryManager(final File basedir, final LocalPathComposer localPathComposer, final String trackingFilename, final TrackingFileManager trackingFileManager, final LocalPathPrefixComposer localPathPrefixComposer) {
        super(basedir, "enhanced", localPathComposer);
        this.trackingFilename = Objects.requireNonNull(trackingFilename);
        this.trackingFileManager = Objects.requireNonNull(trackingFileManager);
        this.localPathPrefixComposer = Objects.requireNonNull(localPathPrefixComposer);
    }
    
    private String concatPaths(final String prefix, final String artifactPath) {
        if (prefix == null || prefix.isEmpty()) {
            return artifactPath;
        }
        return prefix + '/' + artifactPath;
    }
    
    @Override
    public String getPathForLocalArtifact(final Artifact artifact) {
        return this.concatPaths(this.localPathPrefixComposer.getPathPrefixForLocalArtifact(artifact), super.getPathForLocalArtifact(artifact));
    }
    
    @Override
    public String getPathForRemoteArtifact(final Artifact artifact, final RemoteRepository repository, final String context) {
        return this.concatPaths(this.localPathPrefixComposer.getPathPrefixForRemoteArtifact(artifact, repository), super.getPathForRemoteArtifact(artifact, repository, context));
    }
    
    @Override
    public String getPathForLocalMetadata(final Metadata metadata) {
        return this.concatPaths(this.localPathPrefixComposer.getPathPrefixForLocalMetadata(metadata), super.getPathForLocalMetadata(metadata));
    }
    
    @Override
    public String getPathForRemoteMetadata(final Metadata metadata, final RemoteRepository repository, final String context) {
        return this.concatPaths(this.localPathPrefixComposer.getPathPrefixForRemoteMetadata(metadata, repository), super.getPathForRemoteMetadata(metadata, repository, context));
    }
    
    @Override
    public LocalArtifactResult find(final RepositorySystemSession session, final LocalArtifactRequest request) {
        final Artifact artifact = request.getArtifact();
        final LocalArtifactResult result = new LocalArtifactResult(request);
        if (Objects.equals(artifact.getVersion(), artifact.getBaseVersion())) {
            final String path = this.getPathForLocalArtifact(artifact);
            final File file = new File(this.getRepository().getBasedir(), path);
            this.checkFind(file, result);
        }
        if (!result.isAvailable()) {
            for (final RemoteRepository repository : request.getRepositories()) {
                final String path = this.getPathForRemoteArtifact(artifact, repository, request.getContext());
                final File file = new File(this.getRepository().getBasedir(), path);
                this.checkFind(file, result);
                if (result.isAvailable()) {
                    break;
                }
            }
        }
        return result;
    }
    
    private void checkFind(final File file, final LocalArtifactResult result) {
        if (file.isFile()) {
            result.setFile(file);
            final Properties props = this.readRepos(file);
            if (props.get(this.getKey(file, "")) != null) {
                result.setAvailable(true);
            }
            else {
                final String context = result.getRequest().getContext();
                for (final RemoteRepository repository : result.getRequest().getRepositories()) {
                    if (props.get(this.getKey(file, this.getRepositoryKey(repository, context))) != null) {
                        result.setAvailable(true);
                        result.setRepository(repository);
                        break;
                    }
                }
                if (!result.isAvailable() && !this.isTracked(props, file)) {
                    result.setAvailable(true);
                }
            }
        }
    }
    
    @Override
    public void add(final RepositorySystemSession session, final LocalArtifactRegistration request) {
        Collection<String> repositories;
        if (request.getRepository() == null) {
            repositories = Collections.singleton("");
        }
        else {
            repositories = this.getRepositoryKeys(request.getRepository(), request.getContexts());
        }
        if (request.getRepository() == null) {
            this.addArtifact(request.getArtifact(), repositories, null, null);
        }
        else {
            for (final String context : request.getContexts()) {
                this.addArtifact(request.getArtifact(), repositories, request.getRepository(), context);
            }
        }
    }
    
    private Collection<String> getRepositoryKeys(final RemoteRepository repository, final Collection<String> contexts) {
        final Collection<String> keys = new HashSet<String>();
        if (contexts != null) {
            for (final String context : contexts) {
                keys.add(this.getRepositoryKey(repository, context));
            }
        }
        return keys;
    }
    
    private void addArtifact(final Artifact artifact, final Collection<String> repositories, final RemoteRepository repository, final String context) {
        Objects.requireNonNull(artifact, "artifact cannot be null");
        final String path = (repository == null) ? this.getPathForLocalArtifact(artifact) : this.getPathForRemoteArtifact(artifact, repository, context);
        final File file = new File(this.getRepository().getBasedir(), path);
        this.addRepo(file, repositories);
    }
    
    private Properties readRepos(final File artifactFile) {
        final File trackingFile = this.getTrackingFile(artifactFile);
        final Properties props = this.trackingFileManager.read(trackingFile);
        return (props != null) ? props : new Properties();
    }
    
    private void addRepo(final File artifactFile, final Collection<String> repositories) {
        final Map<String, String> updates = new HashMap<String, String>();
        for (final String repository : repositories) {
            updates.put(this.getKey(artifactFile, repository), "");
        }
        final File trackingFile = this.getTrackingFile(artifactFile);
        this.trackingFileManager.update(trackingFile, updates);
    }
    
    private File getTrackingFile(final File artifactFile) {
        return new File(artifactFile.getParentFile(), this.trackingFilename);
    }
    
    private String getKey(final File file, final String repository) {
        return file.getName() + '>' + repository;
    }
    
    private boolean isTracked(final Properties props, final File file) {
        if (props != null) {
            final String keyPrefix = file.getName() + '>';
            for (final Object key : props.keySet()) {
                if (key.toString().startsWith(keyPrefix)) {
                    return true;
                }
            }
        }
        return false;
    }
}
