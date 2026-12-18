// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.util.SneakyThrow;
import org.bukkit.plugin.InvalidPluginException;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.storage.ProviderStorage;

class RuntimePluginEntrypointHandler<T extends ProviderStorage<JavaPlugin>> implements EntrypointHandler
{
    private final T providerStorage;
    
    RuntimePluginEntrypointHandler(final T providerStorage) {
        this.providerStorage = providerStorage;
    }
    
    @Override
    public <T> void register(final Entrypoint<T> entrypoint, final PluginProvider<T> provider) {
        if (!entrypoint.equals(Entrypoint.PLUGIN)) {
            SneakyThrow.sneaky(new InvalidPluginException("Plugin cannot register entrypoints other than PLUGIN during runtime. Tried registering %s!".formatted(entrypoint)));
        }
        this.providerStorage.register((PluginProvider<JavaPlugin>)provider);
    }
    
    @Override
    public void enter(final Entrypoint<?> entrypoint) {
        if (entrypoint != Entrypoint.PLUGIN) {
            throw new IllegalArgumentException("Only plugin entrypoint supported");
        }
        this.providerStorage.enter();
    }
    
    @NotNull
    public T getPluginProviderStorage() {
        return this.providerStorage;
    }
}
