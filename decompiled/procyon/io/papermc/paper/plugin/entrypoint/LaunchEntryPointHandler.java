// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint;

import io.papermc.paper.plugin.storage.ServerPluginProviderStorage;
import io.papermc.paper.plugin.storage.BootstrapProviderStorage;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.provider.PluginProvider;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.HashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import io.papermc.paper.plugin.storage.ProviderStorage;
import java.util.Map;

public class LaunchEntryPointHandler implements EntrypointHandler
{
    public static final LaunchEntryPointHandler INSTANCE;
    private final Map<Entrypoint<?>, ProviderStorage<?>> storage;
    private final Object2BooleanMap<Entrypoint<?>> enteredMap;
    
    LaunchEntryPointHandler() {
        this.storage = new HashMap<Entrypoint<?>, ProviderStorage<?>>();
        this.enteredMap = new Object2BooleanOpenHashMap<Entrypoint<?>>();
        this.populateProviderStorage();
        this.enteredMap.defaultReturnValue(false);
    }
    
    public static void enterBootstrappers() {
        LaunchEntryPointHandler.INSTANCE.enter(Entrypoint.BOOTSTRAPPER);
    }
    
    @Override
    public void enter(final Entrypoint<?> entrypoint) {
        final ProviderStorage<?> storage = this.storage.get(entrypoint);
        if (storage == null) {
            throw new IllegalArgumentException("No storage registered for entrypoint %s.".formatted(entrypoint));
        }
        storage.enter();
        this.enteredMap.put(entrypoint, true);
    }
    
    @Override
    public <T> void register(final Entrypoint<T> entrypoint, final PluginProvider<T> provider) {
        final ProviderStorage<T> storage = this.get(entrypoint);
        if (storage == null) {
            throw new IllegalArgumentException("No storage registered for entrypoint %s.".formatted(entrypoint));
        }
        storage.register(provider);
    }
    
    public <T> ProviderStorage<T> get(final Entrypoint<T> entrypoint) {
        return (ProviderStorage)this.storage.get(entrypoint);
    }
    
    @ApiStatus.Internal
    public Map<Entrypoint<?>, ProviderStorage<?>> getStorage() {
        return this.storage;
    }
    
    public boolean hasEntered(final Entrypoint<?> entrypoint) {
        return this.enteredMap.getBoolean(entrypoint);
    }
    
    public void populateProviderStorage() {
        this.storage.put(Entrypoint.BOOTSTRAPPER, new BootstrapProviderStorage());
        this.storage.put(Entrypoint.PLUGIN, new ServerPluginProviderStorage());
    }
    
    static {
        INSTANCE = new LaunchEntryPointHandler();
    }
}
