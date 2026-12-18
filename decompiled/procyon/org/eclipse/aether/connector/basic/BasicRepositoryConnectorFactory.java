// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.connector.basic;

import org.eclipse.aether.transfer.NoRepositoryConnectorException;
import org.eclipse.aether.spi.connector.RepositoryConnector;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import java.util.Collections;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.spi.checksums.ProvidedChecksumsSource;
import java.util.Map;
import org.eclipse.aether.spi.io.FileProcessor;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicyProvider;
import org.eclipse.aether.spi.connector.layout.RepositoryLayoutProvider;
import org.eclipse.aether.spi.connector.transport.TransporterProvider;
import javax.inject.Named;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.connector.RepositoryConnectorFactory;

@Named("basic")
public final class BasicRepositoryConnectorFactory implements RepositoryConnectorFactory, Service
{
    public static final String NAME = "basic";
    private TransporterProvider transporterProvider;
    private RepositoryLayoutProvider layoutProvider;
    private ChecksumPolicyProvider checksumPolicyProvider;
    private FileProcessor fileProcessor;
    private Map<String, ProvidedChecksumsSource> providedChecksumsSources;
    private float priority;
    
    @Deprecated
    public BasicRepositoryConnectorFactory() {
    }
    
    @Inject
    public BasicRepositoryConnectorFactory(final TransporterProvider transporterProvider, final RepositoryLayoutProvider layoutProvider, final ChecksumPolicyProvider checksumPolicyProvider, final FileProcessor fileProcessor, final Map<String, ProvidedChecksumsSource> providedChecksumsSources) {
        this.setTransporterProvider(transporterProvider);
        this.setRepositoryLayoutProvider(layoutProvider);
        this.setChecksumPolicyProvider(checksumPolicyProvider);
        this.setFileProcessor(fileProcessor);
        this.setProvidedChecksumSources(providedChecksumsSources);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setTransporterProvider(locator.getService(TransporterProvider.class));
        this.setRepositoryLayoutProvider(locator.getService(RepositoryLayoutProvider.class));
        this.setChecksumPolicyProvider(locator.getService(ChecksumPolicyProvider.class));
        this.setFileProcessor(locator.getService(FileProcessor.class));
        this.setProvidedChecksumSources(Collections.emptyMap());
    }
    
    public BasicRepositoryConnectorFactory setTransporterProvider(final TransporterProvider transporterProvider) {
        this.transporterProvider = Objects.requireNonNull(transporterProvider, "transporter provider cannot be null");
        return this;
    }
    
    public BasicRepositoryConnectorFactory setRepositoryLayoutProvider(final RepositoryLayoutProvider layoutProvider) {
        this.layoutProvider = Objects.requireNonNull(layoutProvider, "repository layout provider cannot be null");
        return this;
    }
    
    public BasicRepositoryConnectorFactory setChecksumPolicyProvider(final ChecksumPolicyProvider checksumPolicyProvider) {
        this.checksumPolicyProvider = Objects.requireNonNull(checksumPolicyProvider, "checksum policy provider cannot be null");
        return this;
    }
    
    public BasicRepositoryConnectorFactory setFileProcessor(final FileProcessor fileProcessor) {
        this.fileProcessor = Objects.requireNonNull(fileProcessor, "file processor cannot be null");
        return this;
    }
    
    public BasicRepositoryConnectorFactory setProvidedChecksumSources(final Map<String, ProvidedChecksumsSource> providedChecksumsSources) {
        this.providedChecksumsSources = Objects.requireNonNull(providedChecksumsSources, "provided checksum sources cannot be null");
        return this;
    }
    
    @Override
    public float getPriority() {
        return this.priority;
    }
    
    public BasicRepositoryConnectorFactory setPriority(final float priority) {
        this.priority = priority;
        return this;
    }
    
    @Override
    public RepositoryConnector newInstance(final RepositorySystemSession session, final RemoteRepository repository) throws NoRepositoryConnectorException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        return (RepositoryConnector)new BasicRepositoryConnector(session, repository, this.transporterProvider, this.layoutProvider, this.checksumPolicyProvider, this.fileProcessor, (Map)this.providedChecksumsSources);
    }
}
