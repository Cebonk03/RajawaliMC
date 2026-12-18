// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.transfer.MetadataTransferException;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.impl.UpdateCheck;
import java.io.IOException;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.transfer.MetadataNotFoundException;
import org.eclipse.aether.spi.connector.ArtifactDownload;
import java.util.Collections;
import org.eclipse.aether.spi.connector.MetadataDownload;
import org.eclipse.aether.repository.ArtifactRepository;
import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.metadata.MergeableMetadata;
import java.io.File;
import java.util.ListIterator;
import java.util.Iterator;
import org.eclipse.aether.transform.FileTransformerManager;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.transfer.TransferListener;
import org.eclipse.aether.transform.FileTransformer;
import org.eclipse.aether.impl.MetadataGenerator;
import java.util.List;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.metadata.Metadata;
import java.util.IdentityHashMap;
import org.eclipse.aether.spi.connector.MetadataUpload;
import org.eclipse.aether.spi.connector.ArtifactUpload;
import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.SyncContext;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.deployment.DeploymentException;
import org.eclipse.aether.deployment.DeployResult;
import org.eclipse.aether.deployment.DeployRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Set;
import java.util.ArrayList;
import org.eclipse.aether.impl.OfflineController;
import org.eclipse.aether.spi.synccontext.SyncContextFactory;
import org.eclipse.aether.impl.MetadataGeneratorFactory;
import java.util.Collection;
import org.eclipse.aether.impl.UpdateCheckManager;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.RepositoryConnectorProvider;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.spi.io.FileProcessor;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.Deployer;

@Singleton
@Named
public class DefaultDeployer implements Deployer, Service
{
    private FileProcessor fileProcessor;
    private RepositoryEventDispatcher repositoryEventDispatcher;
    private RepositoryConnectorProvider repositoryConnectorProvider;
    private RemoteRepositoryManager remoteRepositoryManager;
    private UpdateCheckManager updateCheckManager;
    private Collection<MetadataGeneratorFactory> metadataFactories;
    private SyncContextFactory syncContextFactory;
    private OfflineController offlineController;
    
    @Deprecated
    public DefaultDeployer() {
        this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
    }
    
    @Inject
    public DefaultDeployer(final FileProcessor fileProcessor, final RepositoryEventDispatcher repositoryEventDispatcher, final RepositoryConnectorProvider repositoryConnectorProvider, final RemoteRepositoryManager remoteRepositoryManager, final UpdateCheckManager updateCheckManager, final Set<MetadataGeneratorFactory> metadataFactories, final SyncContextFactory syncContextFactory, final OfflineController offlineController) {
        this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
        this.setFileProcessor(fileProcessor);
        this.setRepositoryEventDispatcher(repositoryEventDispatcher);
        this.setRepositoryConnectorProvider(repositoryConnectorProvider);
        this.setRemoteRepositoryManager(remoteRepositoryManager);
        this.setUpdateCheckManager(updateCheckManager);
        this.setMetadataGeneratorFactories(metadataFactories);
        this.setSyncContextFactory(syncContextFactory);
        this.setOfflineController(offlineController);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setFileProcessor(locator.getService(FileProcessor.class));
        this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
        this.setRepositoryConnectorProvider(locator.getService(RepositoryConnectorProvider.class));
        this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
        this.setUpdateCheckManager(locator.getService(UpdateCheckManager.class));
        this.setMetadataGeneratorFactories(locator.getServices(MetadataGeneratorFactory.class));
        this.setSyncContextFactory(locator.getService(SyncContextFactory.class));
        this.setOfflineController(locator.getService(OfflineController.class));
    }
    
    public DefaultDeployer setFileProcessor(final FileProcessor fileProcessor) {
        this.fileProcessor = Objects.requireNonNull(fileProcessor, "file processor cannot be null");
        return this;
    }
    
    public DefaultDeployer setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repository event dispatcher cannot be null");
        return this;
    }
    
    public DefaultDeployer setRepositoryConnectorProvider(final RepositoryConnectorProvider repositoryConnectorProvider) {
        this.repositoryConnectorProvider = Objects.requireNonNull(repositoryConnectorProvider, "repository connector provider cannot be null");
        return this;
    }
    
    public DefaultDeployer setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remote repository provider cannot be null");
        return this;
    }
    
    public DefaultDeployer setUpdateCheckManager(final UpdateCheckManager updateCheckManager) {
        this.updateCheckManager = Objects.requireNonNull(updateCheckManager, "update check manager cannot be null");
        return this;
    }
    
    public DefaultDeployer addMetadataGeneratorFactory(final MetadataGeneratorFactory factory) {
        this.metadataFactories.add(Objects.requireNonNull(factory, "metadata generator factory cannot be null"));
        return this;
    }
    
    public DefaultDeployer setMetadataGeneratorFactories(final Collection<MetadataGeneratorFactory> metadataFactories) {
        if (metadataFactories == null) {
            this.metadataFactories = new ArrayList<MetadataGeneratorFactory>();
        }
        else {
            this.metadataFactories = metadataFactories;
        }
        return this;
    }
    
    public DefaultDeployer setSyncContextFactory(final SyncContextFactory syncContextFactory) {
        this.syncContextFactory = Objects.requireNonNull(syncContextFactory, "sync context factory cannot be null");
        return this;
    }
    
    public DefaultDeployer setOfflineController(final OfflineController offlineController) {
        this.offlineController = Objects.requireNonNull(offlineController, "offline controller cannot be null");
        return this;
    }
    
    @Override
    public DeployResult deploy(final RepositorySystemSession session, final DeployRequest request) throws DeploymentException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(request, "request cannot be null");
        try {
            Utils.checkOffline(session, this.offlineController, request.getRepository());
        }
        catch (final RepositoryOfflineException e) {
            throw new DeploymentException("Cannot deploy while " + request.getRepository().getId() + " (" + request.getRepository().getUrl() + ") is in offline mode", e);
        }
        try (final SyncContext syncContext = this.syncContextFactory.newInstance(session, true)) {
            return this.deploy(syncContext, session, request);
        }
    }
    
    private DeployResult deploy(final SyncContext syncContext, final RepositorySystemSession session, final DeployRequest request) throws DeploymentException {
        final DeployResult result = new DeployResult(request);
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final RemoteRepository repository = request.getRepository();
        RepositoryConnector connector;
        try {
            connector = this.repositoryConnectorProvider.newRepositoryConnector(session, repository);
        }
        catch (final NoRepositoryConnectorException e) {
            throw new DeploymentException("Failed to deploy artifacts/metadata: " + e.getMessage(), e);
        }
        try {
            final List<? extends MetadataGenerator> generators = this.getMetadataGenerators(session, request);
            final FileTransformerManager fileTransformerManager = session.getFileTransformerManager();
            final List<ArtifactUpload> artifactUploads = new ArrayList<ArtifactUpload>();
            final List<MetadataUpload> metadataUploads = new ArrayList<MetadataUpload>();
            final IdentityHashMap<Metadata, Object> processedMetadata = new IdentityHashMap<Metadata, Object>();
            final DefaultDeployer.EventCatapult catapult = new DefaultDeployer.EventCatapult(session, trace, repository, this.repositoryEventDispatcher);
            final List<Artifact> artifacts = new ArrayList<Artifact>(request.getArtifacts());
            List<Metadata> metadatas = Utils.prepareMetadata((List)generators, (List)artifacts);
            syncContext.acquire((Collection)artifacts, (Collection)Utils.combine(request.getMetadata(), (Collection)metadatas));
            for (final Metadata metadata : metadatas) {
                this.upload(metadataUploads, session, metadata, repository, connector, catapult);
                processedMetadata.put(metadata, null);
            }
            final ListIterator<Artifact> iterator = artifacts.listIterator();
            while (iterator.hasNext()) {
                Artifact artifact = iterator.next();
                for (final MetadataGenerator generator : generators) {
                    artifact = generator.transformArtifact(artifact);
                }
                iterator.set(artifact);
                final Collection<FileTransformer> fileTransformers = fileTransformerManager.getTransformersForArtifact(artifact);
                if (!fileTransformers.isEmpty()) {
                    for (final FileTransformer fileTransformer : fileTransformers) {
                        final Artifact targetArtifact = fileTransformer.transformArtifact(artifact);
                        final ArtifactUpload upload = new ArtifactUpload(targetArtifact, artifact.getFile(), fileTransformer);
                        upload.setTrace(trace);
                        upload.setListener((TransferListener)new DefaultDeployer.ArtifactUploadListener(catapult, upload));
                        artifactUploads.add(upload);
                    }
                }
                else {
                    final ArtifactUpload upload2 = new ArtifactUpload(artifact, artifact.getFile());
                    upload2.setTrace(trace);
                    upload2.setListener((TransferListener)new DefaultDeployer.ArtifactUploadListener(catapult, upload2));
                    artifactUploads.add(upload2);
                }
            }
            connector.put(artifactUploads, null);
            for (final ArtifactUpload upload3 : artifactUploads) {
                if (upload3.getException() != null) {
                    throw new DeploymentException("Failed to deploy artifacts: " + upload3.getException().getMessage(), upload3.getException());
                }
                result.addArtifact(upload3.getArtifact());
            }
            metadatas = Utils.finishMetadata((List)generators, (List)artifacts);
            syncContext.acquire((Collection)null, (Collection)metadatas);
            for (final Metadata metadata : metadatas) {
                this.upload(metadataUploads, session, metadata, repository, connector, catapult);
                processedMetadata.put(metadata, null);
            }
            for (final Metadata metadata : request.getMetadata()) {
                if (!processedMetadata.containsKey(metadata)) {
                    this.upload(metadataUploads, session, metadata, repository, connector, catapult);
                    processedMetadata.put(metadata, null);
                }
            }
            connector.put(null, metadataUploads);
            for (final MetadataUpload upload4 : metadataUploads) {
                if (upload4.getException() != null) {
                    throw new DeploymentException("Failed to deploy metadata: " + upload4.getException().getMessage(), upload4.getException());
                }
                result.addMetadata(upload4.getMetadata());
            }
        }
        finally {
            connector.close();
        }
        return result;
    }
    
    private List<? extends MetadataGenerator> getMetadataGenerators(final RepositorySystemSession session, final DeployRequest request) {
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
    
    private void upload(final Collection<MetadataUpload> metadataUploads, final RepositorySystemSession session, final Metadata metadata, final RemoteRepository repository, final RepositoryConnector connector, final DefaultDeployer.EventCatapult catapult) throws DeploymentException {
        final LocalRepositoryManager lrm = session.getLocalRepositoryManager();
        final File basedir = lrm.getRepository().getBasedir();
        final File dstFile = new File(basedir, lrm.getPathForRemoteMetadata(metadata, repository, ""));
        Label_0640: {
            if (metadata instanceof MergeableMetadata) {
                if (!((MergeableMetadata)metadata).isMerged()) {
                    RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_RESOLVING);
                    event.setTrace(catapult.getTrace());
                    event.setMetadata(metadata);
                    event.setRepository((ArtifactRepository)repository);
                    this.repositoryEventDispatcher.dispatch(event.build());
                    event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_DOWNLOADING);
                    event.setTrace(catapult.getTrace());
                    event.setMetadata(metadata);
                    event.setRepository((ArtifactRepository)repository);
                    this.repositoryEventDispatcher.dispatch(event.build());
                    final RepositoryPolicy policy = this.getPolicy(session, repository, metadata.getNature());
                    final MetadataDownload download = new MetadataDownload();
                    download.setMetadata(metadata);
                    download.setFile(dstFile);
                    download.setChecksumPolicy(policy.getChecksumPolicy());
                    download.setListener(SafeTransferListener.wrap(session));
                    download.setTrace(catapult.getTrace());
                    connector.get(null, Collections.singletonList(download));
                    final Exception error = download.getException();
                    if (error instanceof MetadataNotFoundException) {
                        dstFile.delete();
                    }
                    event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_DOWNLOADED);
                    event.setTrace(catapult.getTrace());
                    event.setMetadata(metadata);
                    event.setRepository((ArtifactRepository)repository);
                    event.setException(error);
                    event.setFile(dstFile);
                    this.repositoryEventDispatcher.dispatch(event.build());
                    event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.METADATA_RESOLVED);
                    event.setTrace(catapult.getTrace());
                    event.setMetadata(metadata);
                    event.setRepository((ArtifactRepository)repository);
                    event.setException(error);
                    event.setFile(dstFile);
                    this.repositoryEventDispatcher.dispatch(event.build());
                    if (error != null && !(error instanceof MetadataNotFoundException)) {
                        throw new DeploymentException("Failed to retrieve remote metadata " + metadata + ": " + error.getMessage(), error);
                    }
                }
                try {
                    ((MergeableMetadata)metadata).merge(dstFile, dstFile);
                    break Label_0640;
                }
                catch (final RepositoryException e) {
                    throw new DeploymentException("Failed to update metadata " + metadata + ": " + e.getMessage(), e);
                }
            }
            if (metadata.getFile() == null) {
                throw new DeploymentException("Failed to update metadata " + metadata + ": No file attached.");
            }
            try {
                this.fileProcessor.copy(metadata.getFile(), dstFile);
            }
            catch (final IOException e2) {
                throw new DeploymentException("Failed to update metadata " + metadata + ": " + e2.getMessage(), e2);
            }
        }
        final UpdateCheck<Metadata, MetadataTransferException> check = (UpdateCheck<Metadata, MetadataTransferException>)new UpdateCheck();
        check.setItem((Object)metadata);
        check.setFile(dstFile);
        check.setRepository(repository);
        check.setAuthoritativeRepository(repository);
        this.updateCheckManager.touchMetadata(session, check);
        final MetadataUpload upload = new MetadataUpload(metadata, dstFile);
        upload.setTrace(catapult.getTrace());
        upload.setListener((TransferListener)new DefaultDeployer.MetadataUploadListener(catapult, upload));
        metadataUploads.add(upload);
    }
    
    private RepositoryPolicy getPolicy(final RepositorySystemSession session, final RemoteRepository repository, final Metadata.Nature nature) {
        final boolean releases = !Metadata.Nature.SNAPSHOT.equals((Object)nature);
        final boolean snapshots = !Metadata.Nature.RELEASE.equals((Object)nature);
        return this.remoteRepositoryManager.getPolicy(session, repository, releases, snapshots);
    }
}
