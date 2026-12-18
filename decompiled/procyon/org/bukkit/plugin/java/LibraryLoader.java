// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.java;

import java.io.File;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.artifact.Artifact;
import java.util.Iterator;
import java.net.MalformedURLException;
import org.eclipse.aether.resolution.ArtifactResult;
import java.util.Collection;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.graph.DependencyFilter;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.PluginDescriptionFile;
import org.eclipse.aether.impl.DefaultServiceLocator;
import org.eclipse.aether.transfer.TransferListener;
import java.util.logging.Level;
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
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import java.nio.file.Path;
import java.util.function.Function;
import java.net.URLClassLoader;
import java.net.URL;
import java.util.function.BiFunction;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.DefaultRepositorySystemSession;
import org.eclipse.aether.RepositorySystem;
import java.util.logging.Logger;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class LibraryLoader
{
    private final Logger logger;
    private final RepositorySystem repository;
    private final DefaultRepositorySystemSession session;
    private final List<RemoteRepository> repositories;
    public static BiFunction<URL[], ClassLoader, URLClassLoader> LIBRARY_LOADER_FACTORY;
    public static Function<List<Path>, List<Path>> REMAPPER;
    
    private static List<RemoteRepository> getRepositories() {
        return List.of(new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
    }
    
    public LibraryLoader(@NotNull final Logger logger) {
        this.logger = logger;
        final DefaultServiceLocator locator = MavenRepositorySystemUtils.newServiceLocator();
        locator.addService(RepositoryConnectorFactory.class, BasicRepositoryConnectorFactory.class);
        locator.addService(TransporterFactory.class, HttpTransporterFactory.class);
        this.repository = locator.getService(RepositorySystem.class);
        (this.session = MavenRepositorySystemUtils.newSession()).setSystemProperties(System.getProperties());
        this.session.setChecksumPolicy("fail");
        this.session.setLocalRepositoryManager(this.repository.newLocalRepositoryManager(this.session, new LocalRepository("libraries")));
        this.session.setTransferListener(new AbstractTransferListener(this) {
            @Override
            public void transferStarted(@NotNull final TransferEvent event) {
                logger.log(Level.INFO, "Downloading {0}", event.getResource().getRepositoryUrl() + event.getResource().getResourceName());
            }
        });
        this.session.setSystemProperties(System.getProperties());
        this.session.setReadOnly();
        this.repositories = this.repository.newResolutionRepositories(this.session, getRepositories());
    }
    
    @Nullable
    public ClassLoader createLoader(@NotNull final PluginDescriptionFile desc) {
        return this.createLoader(desc, null);
    }
    
    @Nullable
    public ClassLoader createLoader(@NotNull final PluginDescriptionFile desc, final List<Path> paperLibraryPaths) {
        if (desc.getLibraries().isEmpty() && paperLibraryPaths == null) {
            return null;
        }
        final Logger logger = this.logger;
        final Level info = Level.INFO;
        final String msg = "[{0}] Loading {1} libraries... please wait";
        final Object[] params = new Object[2];
        final int n = 0;
        final String prefix = desc.getPrefix();
        Objects.requireNonNull(desc);
        params[n] = Objects.requireNonNullElseGet(prefix, desc::getName);
        params[1] = desc.getLibraries().size();
        logger.log(info, msg, params);
        final List<Dependency> dependencies = new ArrayList<Dependency>();
        for (final String library : desc.getLibraries()) {
            final Artifact artifact = (Artifact)new DefaultArtifact(library);
            final Dependency dependency = new Dependency(artifact, (String)null);
            dependencies.add(dependency);
        }
        DependencyResult result = null;
        Label_0215: {
            if (!dependencies.isEmpty()) {
                try {
                    result = this.repository.resolveDependencies(this.session, new DependencyRequest(new CollectRequest((Dependency)null, (List)dependencies, (List)this.repositories), (DependencyFilter)null));
                    break Label_0215;
                }
                catch (final DependencyResolutionException ex) {
                    throw new RuntimeException("Error resolving libraries", ex);
                }
            }
            result = null;
        }
        final List<URL> jarFiles = new ArrayList<URL>();
        List<Path> jarPaths = new ArrayList<Path>();
        if (paperLibraryPaths != null) {
            jarPaths.addAll(paperLibraryPaths);
        }
        if (result != null) {
            for (final ArtifactResult artifact2 : result.getArtifactResults()) {
                jarPaths.add(artifact2.getArtifact().getFile().toPath());
            }
        }
        if (LibraryLoader.REMAPPER != null) {
            jarPaths = LibraryLoader.REMAPPER.apply(jarPaths);
        }
        for (final Path path : jarPaths) {
            final File file = path.toFile();
            URL url;
            try {
                url = file.toURI().toURL();
            }
            catch (final MalformedURLException ex2) {
                throw new AssertionError((Object)ex2);
            }
            jarFiles.add(url);
            final Logger logger2 = this.logger;
            final Level info2 = Level.INFO;
            final String msg2 = "[{0}] Loaded library {1}";
            final Object[] params2 = new Object[2];
            final int n2 = 0;
            final String prefix2 = desc.getPrefix();
            Objects.requireNonNull(desc);
            params2[n2] = Objects.requireNonNullElseGet(prefix2, desc::getName);
            params2[1] = file;
            logger2.log(info2, msg2, params2);
        }
        URLClassLoader loader;
        if (LibraryLoader.LIBRARY_LOADER_FACTORY == null) {
            loader = new URLClassLoader(jarFiles.toArray(new URL[jarFiles.size()]), this.getClass().getClassLoader());
        }
        else {
            loader = LibraryLoader.LIBRARY_LOADER_FACTORY.apply(jarFiles.toArray(new URL[jarFiles.size()]), this.getClass().getClassLoader());
        }
        return loader;
    }
}
