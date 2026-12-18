// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.paper;

import com.destroystokyo.paper.util.SneakyThrow;
import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Iterator;
import io.papermc.paper.plugin.provider.configuration.type.DependencyConfiguration;
import java.util.ArrayList;
import java.util.List;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import java.util.Map;
import io.papermc.paper.plugin.provider.util.ProviderUtil;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.provider.ProviderStatus;
import io.papermc.paper.plugin.entrypoint.dependency.DependencyContextHolder;
import io.papermc.paper.plugin.provider.ProviderStatusHolder;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.provider.PluginProvider;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.entrypoint.classloader.PaperPluginClassLoader;
import java.util.jar.JarFile;
import java.nio.file.Path;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.provider.type.PluginTypeFactory;

public class PaperPluginParent
{
    public static final PluginTypeFactory<PaperPluginParent, PaperPluginMeta> FACTORY;
    private final Path path;
    private final JarFile jarFile;
    private final PaperPluginMeta description;
    private final PaperPluginClassLoader classLoader;
    private final PluginProviderContext context;
    private final ComponentLogger logger;
    
    public PaperPluginParent(final Path path, final JarFile jarFile, final PaperPluginMeta description, final PaperPluginClassLoader classLoader, final PluginProviderContext context) {
        this.path = path;
        this.jarFile = jarFile;
        this.description = description;
        this.classLoader = classLoader;
        this.context = context;
        this.logger = context.getLogger();
    }
    
    public boolean shouldCreateBootstrap() {
        return this.description.getBootstrapper() != null;
    }
    
    public PaperBootstrapProvider createBootstrapProvider() {
        return new PaperBootstrapProvider();
    }
    
    public PaperServerPluginProvider createPluginProvider(final PaperBootstrapProvider provider) {
        return new PaperServerPluginProvider(provider);
    }
    
    @Override
    public String toString() {
        return "PaperPluginParent{path=" + String.valueOf(this.path) + ", jarFile=" + String.valueOf(this.jarFile) + ", description=" + String.valueOf(this.description) + ", classLoader=" + String.valueOf(this.classLoader);
    }
    
    static {
        FACTORY = new PaperPluginProviderFactory();
    }
    
    public class PaperBootstrapProvider implements PluginProvider<PluginBootstrap>, ProviderStatusHolder, DependencyContextHolder
    {
        private ProviderStatus status;
        private PluginBootstrap lastProvided;
        
        @NotNull
        @Override
        public Path getSource() {
            return PaperPluginParent.this.path;
        }
        
        @Override
        public JarFile file() {
            return PaperPluginParent.this.jarFile;
        }
        
        @Override
        public PluginBootstrap createInstance() {
            final PluginBootstrap bootstrap = ProviderUtil.loadClass(PaperPluginParent.this.description.getBootstrapper(), PluginBootstrap.class, PaperPluginParent.this.classLoader, () -> this.status = ProviderStatus.ERRORED);
            this.status = ProviderStatus.INITIALIZED;
            return this.lastProvided = bootstrap;
        }
        
        @Override
        public PaperPluginMeta getMeta() {
            return PaperPluginParent.this.description;
        }
        
        @Override
        public ComponentLogger getLogger() {
            return PaperPluginParent.this.logger;
        }
        
        @Override
        public LoadOrderConfiguration createConfiguration(@NotNull final Map<String, PluginProvider<?>> toLoad) {
            return new PaperBootstrapOrderConfiguration(PaperPluginParent.this.description);
        }
        
        @Override
        public List<String> validateDependencies(@NotNull final DependencyContext context) {
            final List<String> missingDependencies = new ArrayList<String>();
            for (final Map.Entry<String, DependencyConfiguration> configuration : this.getMeta().getBootstrapDependencies().entrySet()) {
                final String dependency = configuration.getKey();
                if (configuration.getValue().required() && !context.hasDependency(dependency)) {
                    missingDependencies.add(dependency);
                }
            }
            return missingDependencies;
        }
        
        @Override
        public ProviderStatus getLastProvidedStatus() {
            return this.status;
        }
        
        @Override
        public void setStatus(final ProviderStatus status) {
            this.status = status;
        }
        
        public PluginBootstrap getLastProvided() {
            return this.lastProvided;
        }
        
        @Override
        public void setContext(final DependencyContext context) {
            PaperPluginParent.this.classLoader.refreshClassloaderDependencyTree(context);
        }
        
        @Override
        public String toString() {
            return "PaperBootstrapProvider{parent=" + String.valueOf(PaperPluginParent.this) + "status=" + String.valueOf(this.status) + ", lastProvided=" + String.valueOf(this.lastProvided);
        }
    }
    
    public class PaperServerPluginProvider implements PluginProvider<JavaPlugin>, ProviderStatusHolder, DependencyContextHolder
    {
        private final PaperBootstrapProvider bootstrapProvider;
        private ProviderStatus status;
        
        PaperServerPluginProvider(final PaperBootstrapProvider bootstrapProvider) {
            this.bootstrapProvider = bootstrapProvider;
        }
        
        @NotNull
        @Override
        public Path getSource() {
            return PaperPluginParent.this.path;
        }
        
        @Override
        public JarFile file() {
            return PaperPluginParent.this.jarFile;
        }
        
        @Override
        public JavaPlugin createInstance() {
            PluginBootstrap bootstrap = null;
            if (this.bootstrapProvider != null && this.bootstrapProvider.getLastProvided() != null) {
                bootstrap = this.bootstrapProvider.getLastProvided();
            }
            try {
                JavaPlugin plugin;
                if (bootstrap == null) {
                    plugin = ProviderUtil.loadClass(PaperPluginParent.this.description.getMainClass(), JavaPlugin.class, PaperPluginParent.this.classLoader);
                }
                else {
                    plugin = bootstrap.createPlugin(PaperPluginParent.this.context);
                }
                if (!plugin.getClass().isAssignableFrom(Class.forName(PaperPluginParent.this.description.getMainClass(), true, plugin.getClass().getClassLoader()))) {
                    PaperPluginParent.this.logger.info("Bootstrap of plugin " + PaperPluginParent.this.description.getName() + " provided a plugin instance of class " + plugin.getClass().getName() + " which does not match the plugin declared main class");
                }
                this.status = ProviderStatus.INITIALIZED;
                return plugin;
            }
            catch (final Throwable throwable) {
                this.status = ProviderStatus.ERRORED;
                SneakyThrow.sneaky(throwable);
                throw new AssertionError();
            }
        }
        
        @Override
        public PaperPluginMeta getMeta() {
            return PaperPluginParent.this.description;
        }
        
        @Override
        public ComponentLogger getLogger() {
            return PaperPluginParent.this.logger;
        }
        
        @Override
        public LoadOrderConfiguration createConfiguration(@NotNull final Map<String, PluginProvider<?>> toLoad) {
            return new PaperLoadOrderConfiguration(PaperPluginParent.this.description);
        }
        
        @Override
        public List<String> validateDependencies(@NotNull final DependencyContext context) {
            final List<String> missingDependencies = new ArrayList<String>();
            for (final Map.Entry<String, DependencyConfiguration> dependency : this.getMeta().getServerDependencies().entrySet()) {
                final String name = dependency.getKey();
                if (dependency.getValue().required() && !context.hasDependency(name)) {
                    missingDependencies.add(name);
                }
            }
            return missingDependencies;
        }
        
        @Override
        public ProviderStatus getLastProvidedStatus() {
            return this.status;
        }
        
        @Override
        public void setStatus(final ProviderStatus status) {
            this.status = status;
        }
        
        public boolean shouldSkipCreation() {
            return this.bootstrapProvider != null && this.bootstrapProvider.getLastProvidedStatus() == ProviderStatus.ERRORED;
        }
        
        @Override
        public void setContext(final DependencyContext context) {
            PaperPluginParent.this.classLoader.refreshClassloaderDependencyTree(context);
        }
        
        @Override
        public String toString() {
            return "PaperServerPluginProvider{parent=" + String.valueOf(PaperPluginParent.this) + "bootstrapProvider=" + String.valueOf(this.bootstrapProvider) + ", status=" + String.valueOf(this.status);
        }
    }
}
