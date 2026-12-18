// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import net.minecraft.server.packs.resources.SimpleReloadInstance;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import io.papermc.paper.command.brigadier.PaperCommands;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.commands.Commands;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;

public class ReloadableServerResources
{
    private static final Logger LOGGER;
    private static final CompletableFuture<Unit> DATA_RELOAD_INITIAL_TASK;
    private final ReloadableServerRegistries.Holder fullRegistryHolder;
    public Commands commands;
    private final RecipeManager recipes;
    private final ServerAdvancementManager advancements;
    private final ServerFunctionLibrary functionLibrary;
    private final List<Registry.PendingTags<?>> postponedTags;
    
    private ReloadableServerResources(final LayeredRegistryAccess<RegistryLayer> registryAccess, final HolderLookup.Provider registries, final FeatureFlagSet enabledFeatures, final Commands.CommandSelection commandSelection, final List<Registry.PendingTags<?>> postponedTags, final PermissionSet permissions) {
        this.fullRegistryHolder = new ReloadableServerRegistries.Holder(registryAccess.compositeAccess());
        this.postponedTags = postponedTags;
        this.recipes = new RecipeManager(registries);
        this.commands = new Commands(commandSelection, CommandBuildContext.simple(registries, enabledFeatures), true);
        PaperCommands.INSTANCE.setDispatcher(this.commands, CommandBuildContext.simple(registries, enabledFeatures));
        io.papermc.paper.command.PaperCommands.registerCommands();
        this.advancements = new ServerAdvancementManager(registries);
        this.functionLibrary = new ServerFunctionLibrary(permissions, this.commands.getDispatcher());
    }
    
    public ServerFunctionLibrary getFunctionLibrary() {
        return this.functionLibrary;
    }
    
    public ReloadableServerRegistries.Holder fullRegistries() {
        return this.fullRegistryHolder;
    }
    
    public RecipeManager getRecipeManager() {
        return this.recipes;
    }
    
    public Commands getCommands() {
        return this.commands;
    }
    
    public ServerAdvancementManager getAdvancements() {
        return this.advancements;
    }
    
    public List<PreparableReloadListener> listeners() {
        return List.of(this.recipes, this.functionLibrary, this.advancements);
    }
    
    public static CompletableFuture<ReloadableServerResources> loadResources(final ResourceManager resourceManager, final LayeredRegistryAccess<RegistryLayer> registryAccess, final List<Registry.PendingTags<?>> postponedTags, final FeatureFlagSet enabledFeatures, final Commands.CommandSelection commandSelection, final PermissionSet permissions, final Executor backgroundExecutor, final Executor gameExecutor) {
        return ReloadableServerRegistries.reload(registryAccess, postponedTags, resourceManager, backgroundExecutor).thenCompose(loadResult -> {
            final ReloadableServerResources reloadableServerResources = new ReloadableServerResources(loadResult.layers(), loadResult.lookupWithUpdatedTags(), enabledFeatures, commandSelection, postponedTags, permissions);
            LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent((LifecycleEventType<LifecycleEventOwner, ? extends ReloadableRegistrarEvent<? super PaperCommands>, ?>)LifecycleEvents.COMMANDS, PaperCommands.INSTANCE, BootstrapContext.class, (MinecraftServer.getServer() == null) ? ReloadableRegistrarEvent.Cause.INITIAL : ReloadableRegistrarEvent.Cause.RELOAD);
            return SimpleReloadInstance.create(resourceManager, reloadableServerResources.listeners(), backgroundExecutor, gameExecutor, ReloadableServerResources.DATA_RELOAD_INITIAL_TASK, ReloadableServerResources.LOGGER.isDebugEnabled()).done().thenApply(object -> reloadableServerResources);
        });
    }
    
    public void updateStaticRegistryTags() {
        this.postponedTags.forEach(Registry.PendingTags::apply);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_RELOAD_INITIAL_TASK = CompletableFuture.completedFuture(Unit.INSTANCE);
    }
}
