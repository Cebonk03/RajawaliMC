/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.synchronization;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.synchronization.SuggestionProviders;

final class SuggestionProviders$$Lambda
implements SuggestionProvider {
    private static transient /* synthetic */ String WNXhwVieqX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SuggestionProviders$$Lambda() {
    }

    public CompletableFuture getSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProviders.lambda$static$3(commandContext, suggestionsBuilder);
    }
}

