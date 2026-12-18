/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.java;

import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.maven.repository.internal.MavenRepositorySystemUtils;
import org.bukkit.plugin.PluginDescriptionFile;
import org.eclipse.aether.DefaultRepositorySystemSession;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.connector.basic.BasicRepositoryConnectorFactory;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.impl.DefaultServiceLocator;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.spi.connector.RepositoryConnectorFactory;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;
import org.eclipse.aether.transfer.AbstractTransferListener;
import org.eclipse.aether.transfer.TransferEvent;
import org.eclipse.aether.transport.http.HttpTransporterFactory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public class LibraryLoader {
    private final Logger logger;
    private final RepositorySystem repository;
    private final DefaultRepositorySystemSession session;
    private final List<RemoteRepository> repositories;
    public static BiFunction<URL[], ClassLoader, URLClassLoader> LIBRARY_LOADER_FACTORY;
    public static Function<List<Path>, List<Path>> REMAPPER;
    private static transient /* synthetic */ String QmMEtKWDaA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static List<RemoteRepository> getRepositories() {
        return List.of(new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
    }

    public LibraryLoader(final @NotNull Logger logger) {
        this.logger = logger;
        DefaultServiceLocator locator = MavenRepositorySystemUtils.newServiceLocator();
        locator.addService(RepositoryConnectorFactory.class, BasicRepositoryConnectorFactory.class);
        locator.addService(TransporterFactory.class, HttpTransporterFactory.class);
        this.repository = locator.getService(RepositorySystem.class);
        this.session = MavenRepositorySystemUtils.newSession();
        this.session.setSystemProperties(System.getProperties());
        this.session.setChecksumPolicy("fail");
        this.session.setLocalRepositoryManager(this.repository.newLocalRepositoryManager(this.session, new LocalRepository("libraries")));
        this.session.setTransferListener(new AbstractTransferListener(this){
            private static transient /* synthetic */ String zqWcsfxBgT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void transferStarted(@NotNull TransferEvent event) {
                logger.log(Level.INFO, "Downloading {0}", event.getResource().getRepositoryUrl() + event.getResource().getResourceName());
            }
        });
        this.session.setSystemProperties(System.getProperties());
        this.session.setReadOnly();
        this.repositories = this.repository.newResolutionRepositories(this.session, LibraryLoader.getRepositories());
    }

    @Nullable
    public ClassLoader createLoader(@NotNull PluginDescriptionFile desc) {
        return this.createLoader(desc, null);
    }

    @Nullable
    public ClassLoader createLoader(@NotNull PluginDescriptionFile desc, @Nullable List<Path> paperLibraryPaths) {
        DependencyResult result;
        if (desc.getLibraries().isEmpty() && paperLibraryPaths == null) {
            return null;
        }
        Object[] objectArray = new Object[2];
        objectArray[0] = Objects.requireNonNullElseGet(desc.getPrefix(), desc::getName);
        objectArray[1] = desc.getLibraries().size();
        this.logger.log(Level.INFO, "[{0}] Loading {1} libraries... please wait", objectArray);
        ArrayList<Dependency> dependencies = new ArrayList<Dependency>();
        for (String library : desc.getLibraries()) {
            DefaultArtifact artifact = new DefaultArtifact(library);
            Iterator dependency = new Dependency(artifact, null);
            dependencies.add((Dependency)((Object)dependency));
        }
        if (!dependencies.isEmpty()) {
            try {
                result = this.repository.resolveDependencies(this.session, new DependencyRequest(new CollectRequest((Dependency)null, dependencies, this.repositories), null));
            }
            catch (DependencyResolutionException ex) {
                throw new RuntimeException("Error resolving libraries", ex);
            }
        } else {
            result = null;
        }
        ArrayList<URL> jarFiles = new ArrayList<URL>();
        List<Object> jarPaths = new ArrayList<Path>();
        if (paperLibraryPaths != null) {
            jarPaths.addAll(paperLibraryPaths);
        }
        if (result != null) {
            for (ArtifactResult artifactResult : result.getArtifactResults()) {
                jarPaths.add(artifactResult.getArtifact().getFile().toPath());
            }
        }
        if (REMAPPER != null) {
            jarPaths = REMAPPER.apply(jarPaths);
        }
        for (Path path : jarPaths) {
            URL url;
            File file = path.toFile();
            try {
                url = file.toURI().toURL();
            }
            catch (MalformedURLException ex) {
                throw new AssertionError((Object)ex);
            }
            jarFiles.add(url);
            Object[] objectArray2 = new Object[2];
            objectArray2[0] = Objects.requireNonNullElseGet(desc.getPrefix(), desc::getName);
            objectArray2[1] = file;
            this.logger.log(Level.INFO, "[{0}] Loaded library {1}", objectArray2);
        }
        URLClassLoader loader = LIBRARY_LOADER_FACTORY == null ? new URLClassLoader(jarFiles.toArray(new URL[jarFiles.size()]), this.getClass().getClassLoader()) : LIBRARY_LOADER_FACTORY.apply(jarFiles.toArray(new URL[jarFiles.size()]), this.getClass().getClassLoader());
        return loader;
    }
}

