// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import java.util.Objects;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.localrepo.LocalRepositoryManagerFactory;

@Singleton
@Named("enhanced")
public class EnhancedLocalRepositoryManagerFactory implements LocalRepositoryManagerFactory, Service
{
    public static final String NAME = "enhanced";
    private static final String CONFIG_PROP_TRACKING_FILENAME = "aether.enhancedLocalRepository.trackingFilename";
    private static final String DEFAULT_TRACKING_FILENAME = "_remote.repositories";
    private float priority;
    private LocalPathComposer localPathComposer;
    private TrackingFileManager trackingFileManager;
    private LocalPathPrefixComposerFactory localPathPrefixComposerFactory;
    
    @Deprecated
    public EnhancedLocalRepositoryManagerFactory() {
        this.priority = 10.0f;
    }
    
    @Inject
    public EnhancedLocalRepositoryManagerFactory(final LocalPathComposer localPathComposer, final TrackingFileManager trackingFileManager, final LocalPathPrefixComposerFactory localPathPrefixComposerFactory) {
        this.priority = 10.0f;
        this.localPathComposer = Objects.requireNonNull(localPathComposer);
        this.trackingFileManager = Objects.requireNonNull(trackingFileManager);
        this.localPathPrefixComposerFactory = Objects.requireNonNull(localPathPrefixComposerFactory);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.localPathComposer = Objects.requireNonNull((LocalPathComposer)locator.getService((Class<T>)LocalPathComposer.class));
        this.trackingFileManager = Objects.requireNonNull((TrackingFileManager)locator.getService((Class<T>)TrackingFileManager.class));
        this.localPathPrefixComposerFactory = new DefaultLocalPathPrefixComposerFactory();
    }
    
    @Override
    public LocalRepositoryManager newInstance(final RepositorySystemSession session, final LocalRepository repository) throws NoLocalRepositoryManagerException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        String trackingFilename = ConfigUtils.getString(session, "", "aether.enhancedLocalRepository.trackingFilename");
        if (trackingFilename.isEmpty() || trackingFilename.contains("/") || trackingFilename.contains("\\") || trackingFilename.contains("..")) {
            trackingFilename = "_remote.repositories";
        }
        if ("".equals(repository.getContentType()) || "default".equals(repository.getContentType())) {
            return new EnhancedLocalRepositoryManager(repository.getBasedir(), this.localPathComposer, trackingFilename, this.trackingFileManager, this.localPathPrefixComposerFactory.createComposer(session));
        }
        throw new NoLocalRepositoryManagerException(repository);
    }
    
    @Override
    public float getPriority() {
        return this.priority;
    }
    
    public EnhancedLocalRepositoryManagerFactory setPriority(final float priority) {
        this.priority = priority;
        return this;
    }
}
