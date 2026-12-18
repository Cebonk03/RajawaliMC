/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.ScoreHolderArgument;

final class ScoreHolderArgument$$Lambda
implements SuggestionProvider {
    private static transient /* synthetic */ String GdcmBmzFSB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ScoreHolderArgument$$Lambda() {
    }

    public CompletableFuture getSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
        return ScoreHolderArgument.lambda$static$1(commandContext, suggestionsBuilder);
    }
}

