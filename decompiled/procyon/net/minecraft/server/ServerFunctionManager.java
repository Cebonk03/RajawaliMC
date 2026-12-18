// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.Commands;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.nbt.CompoundTag;
import java.util.Iterator;
import net.minecraft.commands.arguments.EntityArgument;
import com.universeprojects.config.UniverseConfig;
import java.util.Collection;
import com.mojang.brigadier.CommandDispatcher;
import com.google.common.collect.ImmutableList;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class ServerFunctionManager
{
    private static final Logger LOGGER;
    private static final Identifier TICK_FUNCTION_TAG;
    private static final Identifier LOAD_FUNCTION_TAG;
    private final MinecraftServer server;
    private List<CommandFunction<CommandSourceStack>> ticking;
    private boolean postReload;
    private ServerFunctionLibrary library;
    int cachedDatapackTicks;
    
    public ServerFunctionManager(final MinecraftServer server, final ServerFunctionLibrary library) {
        this.ticking = (List<CommandFunction<CommandSourceStack>>)ImmutableList.of();
        this.cachedDatapackTicks = 0;
        this.server = server;
        this.postReload(this.library = library);
    }
    
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return this.server.getCommands().getDispatcher();
    }
    
    public void tick() {
        if (this.server.tickRateManager().runsNormally()) {
            if (this.postReload) {
                this.postReload = false;
                final Collection<CommandFunction<CommandSourceStack>> tag = this.library.getTag(ServerFunctionManager.LOAD_FUNCTION_TAG);
                this.executeTagFunctions(tag, ServerFunctionManager.LOAD_FUNCTION_TAG);
            }
            this.executeTagFunctions(this.ticking, ServerFunctionManager.TICK_FUNCTION_TAG);
            if (UniverseConfig.optimiseDataPacks && ++this.cachedDatapackTicks > 1) {
                EntityArgument.TICK_ENTITY_CACHE.clear();
                this.cachedDatapackTicks = 0;
            }
        }
    }
    
    private void executeTagFunctions(final Collection<CommandFunction<CommandSourceStack>> functionObjects, final Identifier identifier) {
        for (final CommandFunction<CommandSourceStack> commandFunction : functionObjects) {
            this.execute(commandFunction, this.getGameLoopSender());
        }
    }
    
    public void execute(final CommandFunction<CommandSourceStack> function, final CommandSourceStack source) {
        try {
            final InstantiatedFunction<CommandSourceStack> instantiatedFunction = function.instantiate(null, this.getDispatcher());
            Commands.executeCommandInContext(source, contextConsumer -> ExecutionContext.queueInitialFunctionCall(contextConsumer, instantiatedFunction, source, CommandResultCallback.EMPTY));
        }
        catch (final FunctionInstantiationException ex) {}
        catch (final Exception var10) {
            ServerFunctionManager.LOGGER.warn("Failed to execute function {}", function.id(), var10);
        }
    }
    
    public void replaceLibrary(final ServerFunctionLibrary reloader) {
        this.postReload(this.library = reloader);
    }
    
    private void postReload(final ServerFunctionLibrary reloader) {
        this.ticking = List.copyOf((Collection<? extends CommandFunction<CommandSourceStack>>)reloader.getTag(ServerFunctionManager.TICK_FUNCTION_TAG));
        this.postReload = true;
    }
    
    public CommandSourceStack getGameLoopSender() {
        return this.server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput();
    }
    
    public Optional<CommandFunction<CommandSourceStack>> get(final Identifier function) {
        return this.library.getFunction(function);
    }
    
    public List<CommandFunction<CommandSourceStack>> getTag(final Identifier tag) {
        return this.library.getTag(tag);
    }
    
    public Iterable<Identifier> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }
    
    public Iterable<Identifier> getTagNames() {
        return this.library.getAvailableTags();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        TICK_FUNCTION_TAG = Identifier.withDefaultNamespace("tick");
        LOAD_FUNCTION_TAG = Identifier.withDefaultNamespace("load");
    }
}
