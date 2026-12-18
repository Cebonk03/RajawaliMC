/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.manager;

import com.destroystokyo.paper.util.SneakyThrow;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.storage.ProviderStorage;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

class RuntimePluginEntrypointHandler<T extends ProviderStorage<JavaPlugin>>
implements EntrypointHandler {
    private final T providerStorage;
    private static transient /* synthetic */ String qKIzPIczNb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    RuntimePluginEntrypointHandler(T providerStorage) {
        this.providerStorage = providerStorage;
    }

    @Override
    public <T> void register(Entrypoint<T> entrypoint, PluginProvider<T> provider) {
        if (!entrypoint.equals(Entrypoint.PLUGIN)) {
            SneakyThrow.sneaky(new InvalidPluginException("Plugin cannot register entrypoints other than PLUGIN during runtime. Tried registering %s!".formatted(entrypoint)));
        }
        this.providerStorage.register(provider);
    }

    @Override
    public void enter(Entrypoint<?> entrypoint) {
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

