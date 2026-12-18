/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionLibrary;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.slf4j.Logger;

public class ServerFunctionManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier TICK_FUNCTION_TAG = Identifier.withDefaultNamespace("tick");
    private static final Identifier LOAD_FUNCTION_TAG = Identifier.withDefaultNamespace("load");
    private final MinecraftServer server;
    private List<CommandFunction<CommandSourceStack>> ticking = ImmutableList.of();
    private boolean postReload;
    private ServerFunctionLibrary library;
    int cachedDatapackTicks = 0;
    private static transient /* synthetic */ String cBqCqCKgfv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerFunctionManager(MinecraftServer server, ServerFunctionLibrary library) {
        this.server = server;
        this.library = library;
        this.postReload(library);
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return this.server.getCommands().getDispatcher();
    }

    public void tick() {
        if (this.server.tickRateManager().runsNormally()) {
            if (this.postReload) {
                this.postReload = false;
                List<CommandFunction<CommandSourceStack>> tag = this.library.getTag(LOAD_FUNCTION_TAG);
                this.executeTagFunctions(tag, LOAD_FUNCTION_TAG);
            }
            this.executeTagFunctions(this.ticking, TICK_FUNCTION_TAG);
            if (UniverseConfig.optimiseDataPacks && ++this.cachedDatapackTicks > 1) {
                EntityArgument.TICK_ENTITY_CACHE.clear();
                this.cachedDatapackTicks = 0;
            }
        }
    }

    private void executeTagFunctions(Collection<CommandFunction<CommandSourceStack>> functionObjects, Identifier identifier) {
        for (CommandFunction<CommandSourceStack> commandFunction : functionObjects) {
            this.execute(commandFunction, this.getGameLoopSender());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void execute(CommandFunction<CommandSourceStack> function, CommandSourceStack source) {
        try {
            InstantiatedFunction<CommandSourceStack> instantiatedFunction = function.instantiate(null, this.getDispatcher());
            Commands.executeCommandInContext(source, contextConsumer -> ExecutionContext.queueInitialFunctionCall(contextConsumer, instantiatedFunction, source, CommandResultCallback.EMPTY));
        }
        catch (FunctionInstantiationException instantiatedFunction) {
        }
        catch (Exception var10) {
            LOGGER.warn("Failed to execute function {}", (Object)function.id(), (Object)var10);
        }
    }

    public void replaceLibrary(ServerFunctionLibrary reloader) {
        this.library = reloader;
        this.postReload(reloader);
    }

    private void postReload(ServerFunctionLibrary reloader) {
        this.ticking = List.copyOf(reloader.getTag(TICK_FUNCTION_TAG));
        this.postReload = true;
    }

    public CommandSourceStack getGameLoopSender() {
        return this.server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput();
    }

    public Optional<CommandFunction<CommandSourceStack>> get(Identifier function) {
        return this.library.getFunction(function);
    }

    public List<CommandFunction<CommandSourceStack>> getTag(Identifier tag) {
        return this.library.getTag(tag);
    }

    public Iterable<Identifier> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }

    public Iterable<Identifier> getTagNames() {
        return this.library.getAvailableTags();
    }
}

