// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.repository.LocalMetadataRegistration;
import org.eclipse.aether.metadata.MergeableMetadata;
import java.io.InputStream;
import org.eclipse.aether.repository.LocalArtifactRegistration;
import java.io.File;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.transform.FileTransformer;
import java.util.ListIterator;
import java.util.Iterator;
import org.eclipse.aether.impl.MetadataGenerator;
import java.util.List;
import org.eclipse.aether.metadata.Metadata;
import java.util.IdentityHashMap;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.installation.InstallationException;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.installation.InstallResult;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.MetadataGeneratorFactory;
import java.util.Collection;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.spi.io.FileProcessor;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.Installer;

@Singleton
@Named
public class DefaultInstaller implements Installer, Service
{
    private static final Logger LOGGER;
    private FileProcessor fileProcessor;
    private RepositoryEventDispatcher repositoryEventDispatcher;
    private Collection<MetadataGeneratorFactory> metadataFactories;
    private SyncContextFactory syncContextFactory;
    
    @Deprecated
    public DefaultInstaller() {
        this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
    }
    
    @Inject
    public DefaultInstaller(final FileProcessor fileProcessor, final RepositoryEventDispatcher repositoryEventDispatcher, final Set<MetadataGeneratorFactory> metadataFactories, final SyncContextFactory syncContextFactory) {
        this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
        this.setFileProcessor(fileProcessor);
        this.setRepositoryEventDispatcher(repositoryEventDispatcher);
        this.setMetadataGeneratorFactories(metadataFactories);
        this.setSyncContextFactory(syncContextFactory);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setFileProcessor(locator.getService(FileProcessor.class));
        this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
        this.setMetadataGeneratorFactories(locator.getServices(MetadataGeneratorFactory.class));
        this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
    }
    
    public DefaultInstaller setFileProcessor(final FileProcessor fileProcessor) {
        this.fileProcessor = Objects.requireNonNull(fileProcessor, "file processor cannot be null");
        return this;
    }
    
    public DefaultInstaller setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
        return this;
    }
    
    public DefaultInstaller addMetadataGeneratorFactory(final MetadataGeneratorFactory factory) {
        this.metadataFactories.add(Objects.requireNonNull(factory, "metadata generator factory cannot be null"));
        return this;
    }
    
    public DefaultInstaller setMetadataGeneratorFactories(final Collection<MetadataGeneratorFactory> metadataFactories) {
        if (metadataFactories == null) {
            this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
        }
        else {
            this.metadataFactories = metadataFactories;
        }
        return this;
    }
    
    public DefaultInstaller setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
        return this;
    }
    
    @Override
    public InstallResult install(final RepositorySystemSession session, final InstallRequest request) throws InstallationException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        try (final SyncContext syncContext = this.syncContextFactory.newInstance(session, false)) {
            return this.install(syncContext, session, request);
        }
    }
    
    private InstallResult install(final SyncContext syncContext, final RepositorySystemSession session, final InstallRequest request) throws InstallationException {
        final InstallResult result = new InstallResult(request);
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final List<? extends MetadataGenerator> generators = this.getMetadataGenerators(session, request);
        final List<Artifact> artifacts = new ArrayList<Artifact>(request.getArtifacts());
        final IdentityHashMap<Metadata, Object> processedMetadata = new IdentityHashMap<Metadata, Object>();
        List<Metadata> metadatas = Utils.prepareMetadata((List)generators, (List)artifacts);
        syncContext.acquire((Collection)artifacts, (Collection)Utils.combine(request.getMetadata(), (Collection)metadatas));
        for (final Metadata metadata : metadatas) {
            this.install(session, trace, metadata);
            processedMetadata.put(metadata, null);
            result.addMetadata(metadata);
        }
        final ListIterator<Artifact> iterator = artifacts.listIterator();
        while (iterator.hasNext()) {
            Artifact artifact = iterator.next();
            for (final MetadataGenerator generator : generators) {
                artifact = generator.transformArtifact(artifact);
            }
            iterator.set(artifact);
            this.install(session, trace, artifact);
            result.addArtifact(artifact);
        }
        metadatas = Utils.finishMetadata((List)generators, (List)artifacts);
        syncContext.acquire((Collection)null, (Collection)metadatas);
        for (final Metadata metadata : metadatas) {
            this.install(session, trace, metadata);
            processedMetadata.put(metadata, null);
            result.addMetadata(metadata);
        }
        for (final Metadata metadata : request.getMetadata()) {
            if (!processedMetadata.containsKey(metadata)) {
                this.install(session, trace, metadata);
                result.addMetadata(metadata);
            }
        }
        return result;
    }
    
    private List<? extends MetadataGenerator> getMetadataGenerators(final RepositorySystemSession session, final InstallRequest request) {
        final PrioritizedComponents<MetadataGeneratorFactory> factories = Utils.sortMetadataGeneratorFactories(session, (Collection)this.metadataFactories);
        final List<MetadataGenerator> generators = new ArrayList<MetadataGenerator>();
        for (final PrioritizedComponent<MetadataGeneratorFactory> factory : factories.getEnabled()) {
            final MetadataGenerator generator = factory.getComponent().newInstance(session, request);
            if (generator != null) {
                generators.add(generator);
            }
        }
        return generators;
    }
    
    private void install(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact) throws InstallationException {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        final File srcFile = artifact.getFile();
        final Collection<FileTransformer> fileTransformers = session.getFileTransformerManager().getTransformersForArtifact(artifact);
        if (fileTransformers.isEmpty()) {
            this.install(session, trace, artifact, lrm, srcFile, null);
        }
        else {
            for (final FileTransformer fileTransformer : fileTransformers) {
                this.install(session, trace, artifact, lrm, srcFile, fileTransformer);
            }
        }
    }
    
    private void install(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final LocalRepositoryManager lrm, final File srcFile, final FileTransformer fileTransformer) throws InstallationException {
        Artifact targetArtifact;
        if (fileTransformer != null) {
            targetArtifact = fileTransformer.transformArtifact(artifact);
        }
        else {
            targetArtifact = artifact;
        }
        final File dstFile = new File(lrm.getRepository().getBasedir(), lrm.getPathForLocalArtifact(targetArtifact));
        this.artifactInstalling(session, trace, targetArtifact, dstFile);
        Exception exception = null;
        try {
            if (dstFile.equals(srcFile)) {
                throw new IllegalStateException("cannot install " + dstFile + " to same path");
            }
            final boolean copy = "pom".equals(targetArtifact.getExtension()) || srcFile.lastModified() != dstFile.lastModified() || srcFile.length() != dstFile.length() || !srcFile.exists();
            if (!copy) {
                DefaultInstaller.LOGGER.debug("Skipped re-installing {} to {}, seems unchanged", srcFile, dstFile);
            }
            else if (fileTransformer != null) {
                try (final InputStream is = fileTransformer.transformData(srcFile)) {
                    this.fileProcessor.write(dstFile, is);
                    dstFile.setLastModified(srcFile.lastModified());
                }
            }
            else {
                this.fileProcessor.copy(srcFile, dstFile);
                dstFile.setLastModified(srcFile.lastModified());
            }
            lrm.add(session, new LocalArtifactRegistration(targetArtifact));
        }
        catch (final Exception e) {
            exception = e;
            throw new InstallationException("Failed to install artifact " + targetArtifact + ": " + e.getMessage(), e);
        }
        finally {
            this.artifactInstalled(session, trace, targetArtifact, dstFile, exception);
        }
    }
    
    private void install(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata) throws InstallationException {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        final File dstFile = new File(lrm.getRepository().getBasedir(), lrm.getPathForLocalMetadata(metadata));
        this.metadataInstalling(session, trace, metadata, dstFile);
        Exception exception = null;
        try {
            if (metadata instanceof MergeableMetadata) {
                ((MergeableMetadata)metadata).merge(dstFile, dstFile);
            }
            else {
                if (dstFile.equals(metadata.getFile())) {
                    throw new IllegalStateException("cannot install " + dstFile + " to same path");
                }
                this.fileProcessor.copy(metadata.getFile(), dstFile);
            }
            lrm.add(session, new LocalMetadataRegistration(metadata));
        }
        catch (final Exception e) {
            exception = e;
            throw new InstallationException("Failed to install metadata " + metadata + ": " + e.getMessage(), e);
        }
        finally {
            this.metadataInstalled(session, trace, metadata, dstFile, exception);
        }
    }
    
    private void artifactInstalling(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final File dstFile) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_INSTALLING);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setRepository((ArtifactRepository)session.getLocalRepositoryManager().getRepository());
        event.setFile(dstFile);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void artifactInstalled(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final File dstFile, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_INSTALLED);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setRepository((ArtifactRepository)session.getLocalRepositoryManager().getRepository());
        event.setFile(dstFile);
        event.setException(exception);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void metadataInstalling(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final File dstFile) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_INSTALLING);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository((ArtifactRepository)session.getLocalRepositoryManager().getRepository());
        event.setFile(dstFile);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void metadataInstalled(final RepositorySystemSession session, final RequestTrace trace, final Metadata metadata, final File dstFile, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_INSTALLED);
        event.setTrace(trace);
        event.setMetadata(metadata);
        event.setRepository((ArtifactRepository)session.getLocalRepositoryManager().getRepository());
        event.setFile(dstFile);
        event.setException(exception);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultInstaller.class);
    }
}
