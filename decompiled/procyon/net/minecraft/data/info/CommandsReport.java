// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import java.util.concurrent.CompletionStage;
import com.mojang.brigadier.CommandDispatcher;
import java.nio.file.Path;
import com.google.gson.JsonElement;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.commands.Commands;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class CommandsReport implements DataProvider
{
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public CommandsReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("commands.json");
        return this.registries.thenCompose(lookupProvider -> {
            final CommandDispatcher<CommandSourceStack> dispatcher = new Commands(Commands.CommandSelection.ALL, Commands.createValidationContext(lookupProvider)).getDispatcher();
            return DataProvider.saveStable(output, ArgumentUtils.serializeNodeToJson(dispatcher, dispatcher.getRoot()), path);
        });
    }
    
    @Override
    public final String getName() {
        return "Command Syntax";
    }
}
