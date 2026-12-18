// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library.impl;

import org.slf4j.LoggerFactory;
import java.io.File;
import java.util.Iterator;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.DependencyResolutionException;
import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import org.eclipse.aether.graph.DependencyFilter;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.collection.CollectRequest;
import io.papermc.paper.plugin.loader.library.LibraryStore;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.Objects;
import org.eclipse.aether.impl.DefaultServiceLocator;
import org.eclipse.aether.transfer.TransferListener;
import org.eclipse.aether.transfer.TransferCancelledException;
import org.eclipse.aether.transfer.TransferEvent;
import org.eclipse.aether.transfer.AbstractTransferListener;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.LocalRepository;
import java.util.Map;
import org.eclipse.aether.transport.http.HttpTransporterFactory;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;
import org.eclipse.aether.connector.basic.BasicRepositoryConnectorFactory;
import org.eclipse.aether.spi.connector.RepositoryConnectorFactory;
import org.apache.maven.repository.internal.MavenRepositorySystemUtils;
import java.util.ArrayList;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.DefaultRepositorySystemSession;
import org.eclipse.aether.RepositorySystem;
import org.slf4j.Logger;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;

@NullMarked
public class MavenLibraryResolver implements ClassPathLibrary
{
    public static final String MAVEN_CENTRAL_DEFAULT_MIRROR;
    private static final List<String> MAVEN_CENTRAL_URLS;
    private static final Logger LOGGER;
    private final RepositorySystem repository;
    private final DefaultRepositorySystemSession session;
    private final List<RemoteRepository> repositories;
    private final List<Dependency> dependencies;
    
    public MavenLibraryResolver() {
        this.repositories = new ArrayList<RemoteRepository>();
        this.dependencies = new ArrayList<Dependency>();
        final DefaultServiceLocator locator = MavenRepositorySystemUtils.newServiceLocator();
        locator.addService(RepositoryConnectorFactory.class, BasicRepositoryConnectorFactory.class);
        locator.addService(TransporterFactory.class, HttpTransporterFactory.class);
        this.repository = locator.getService(RepositorySystem.class);
        (this.session = MavenRepositorySystemUtils.newSession()).setSystemProperties(System.getProperties());
        this.session.setChecksumPolicy("fail");
        this.session.setLocalRepositoryManager(this.repository.newLocalRepositoryManager(this.session, new LocalRepository("libraries")));
        this.session.setTransferListener(new AbstractTransferListener(this) {
            @Override
            public void transferInitiated(final TransferEvent event) throws TransferCancelledException {
                MavenLibraryResolver.LOGGER.info("Downloading {}", event.getResource().getRepositoryUrl() + event.getResource().getResourceName());
            }
        });
        this.session.setReadOnly();
    }
    
    public void addDependency(final Dependency dependency) {
        this.dependencies.add(dependency);
    }
    
    public void addRepository(final RemoteRepository remoteRepository) {
        final Stream<Object> stream = MavenLibraryResolver.MAVEN_CENTRAL_URLS.stream();
        final String url = remoteRepository.getUrl();
        Objects.requireNonNull(url);
        if (stream.anyMatch((Predicate<? super Object>)url::startsWith)) {
            MavenLibraryResolver.LOGGER.warn("Use of Maven Central as a CDN is against the Maven Central Terms of Service. Use MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR instead.", new RuntimeException("Plugin used Maven Central for library resolution (%s)".formatted(remoteRepository.toString())));
        }
        this.repositories.add(remoteRepository);
    }
    
    @Override
    public void register(final LibraryStore store) throws LibraryLoadingException {
        final List<RemoteRepository> repos = this.repository.newResolutionRepositories(this.session, this.repositories);
        DependencyResult result;
        try {
            result = this.repository.resolveDependencies(this.session, new DependencyRequest(new CollectRequest((Dependency)null, (List)this.dependencies, (List)repos), (DependencyFilter)null));
        }
        catch (final DependencyResolutionException ex) {
            throw new LibraryLoadingException("Error resolving libraries", ex);
        }
        for (final ArtifactResult artifact : result.getArtifactResults()) {
            final File file = artifact.getArtifact().getFile();
            store.addLibrary(file.toPath());
        }
    }
    
    private static String getDefaultMavenCentralMirror() {
        String central = System.getenv("PAPER_DEFAULT_CENTRAL_REPOSITORY");
        if (central == null) {
            central = System.getProperty("org.bukkit.plugin.java.LibraryLoader.centralURL");
        }
        if (central == null) {
            central = "https://maven-central.storage-download.googleapis.com/maven2";
        }
        return central;
    }
    
    static {
        MAVEN_CENTRAL_DEFAULT_MIRROR = getDefaultMavenCentralMirror();
        MAVEN_CENTRAL_URLS = List.of("https://repo1.maven.org/maven2", "http://repo1.maven.org/maven2", "https://repo.maven.apache.org/maven2", "http://repo.maven.apache.org/maven2");
        LOGGER = LoggerFactory.getLogger("MavenLibraryResolver");
    }
}
