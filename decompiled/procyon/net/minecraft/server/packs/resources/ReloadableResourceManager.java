// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.stream.Stream;
import java.util.Map;
import java.util.function.Predicate;
import java.util.Set;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.server.packs.PackResources;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import com.google.common.collect.Lists;
import net.minecraft.server.packs.PackType;
import java.util.List;
import org.slf4j.Logger;

public class ReloadableResourceManager implements ResourceManager, AutoCloseable
{
    private static final Logger LOGGER;
    private CloseableResourceManager resources;
    private final List<PreparableReloadListener> listeners;
    private final PackType type;
    
    public ReloadableResourceManager(final PackType type) {
        this.listeners = (List<PreparableReloadListener>)Lists.newArrayList();
        this.type = type;
        this.resources = new MultiPackResourceManager(type, List.of());
    }
    
    @Override
    public void close() {
        this.resources.close();
    }
    
    public void registerReloadListener(final PreparableReloadListener listener) {
        this.listeners.add(listener);
    }
    
    public ReloadInstance createReload(final Executor backgroundExecutor, final Executor gameExecutor, final CompletableFuture<Unit> waitingFor, final List<PackResources> resourcePacks) {
        ReloadableResourceManager.LOGGER.info("Reloading ResourceManager: {}", LogUtils.defer(() -> resourcePacks.stream().map(PackResources::packId).collect(Collectors.joining(", "))));
        this.resources.close();
        this.resources = new MultiPackResourceManager(this.type, resourcePacks);
        return SimpleReloadInstance.create(this.resources, this.listeners, backgroundExecutor, gameExecutor, waitingFor, ReloadableResourceManager.LOGGER.isDebugEnabled());
    }
    
    @Override
    public Optional<Resource> getResource(final Identifier location) {
        return this.resources.getResource(location);
    }
    
    @Override
    public Set<String> getNamespaces() {
        return this.resources.getNamespaces();
    }
    
    @Override
    public List<Resource> getResourceStack(final Identifier location) {
        return this.resources.getResourceStack(location);
    }
    
    @Override
    public Map<Identifier, Resource> listResources(final String path, final Predicate<Identifier> filter) {
        return this.resources.listResources(path, filter);
    }
    
    @Override
    public Map<Identifier, List<Resource>> listResourceStacks(final String path, final Predicate<Identifier> filter) {
        return this.resources.listResourceStacks(path, filter);
    }
    
    @Override
    public Stream<PackResources> listPacks() {
        return this.resources.listPacks();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
