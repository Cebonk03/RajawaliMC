// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.world.RandomSequence;
import net.minecraft.world.RandomSequences;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.advancements.criterion.MinMaxBounds;
import java.util.List;
import net.minecraft.commands.SharedSuggestionProvider;
import com.google.common.collect.Lists;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class RandomCommand
{
    private static final SimpleCommandExceptionType ERROR_RANGE_TOO_LARGE;
    private static final SimpleCommandExceptionType ERROR_RANGE_TOO_SMALL;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("random").then((ArgumentBuilder<CommandSourceStack, ?>)drawRandomValueTree("value", false)).then(drawRandomValueTree("roll", true)).then(Commands.literal("reset").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("*").executes(context -> resetAllSequences(context.getSource())).then(Commands.argument("seed", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(context -> resetAllSequencesAndSetNewDefaults(context.getSource(), IntegerArgumentType.getInteger(context, "seed"), true, true)).then(Commands.argument("includeWorldSeed", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> resetAllSequencesAndSetNewDefaults(context.getSource(), IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), true)).then(Commands.argument("includeSequenceId", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> resetAllSequencesAndSetNewDefaults(context.getSource(), IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), BoolArgumentType.getBool(context, "includeSequenceId"))))))).then(Commands.argument("sequence", (ArgumentType<Object>)IdentifierArgument.id()).suggests(RandomCommand::suggestRandomSequence).executes(context -> resetSequence(context.getSource(), IdentifierArgument.getId(context, "sequence"))).then(Commands.argument("seed", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(context -> resetSequence(context.getSource(), IdentifierArgument.getId(context, "sequence"), IntegerArgumentType.getInteger(context, "seed"), true, true)).then(Commands.argument("includeWorldSeed", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> resetSequence(context.getSource(), IdentifierArgument.getId(context, "sequence"), IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), true)).then(Commands.argument("includeSequenceId", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> resetSequence(context.getSource(), IdentifierArgument.getId(context, "sequence"), IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), BoolArgumentType.getBool(context, "includeSequenceId")))))))));
    }
    
    private static LiteralArgumentBuilder<CommandSourceStack> drawRandomValueTree(final String subcommand, final boolean displayResult) {
        return Commands.literal(subcommand).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("range", (ArgumentType<Object>)RangeArgument.intRange()).executes(context -> randomSample(context.getSource(), RangeArgument.Ints.getRange(context, "range"), null, displayResult)).then(Commands.argument("sequence", (ArgumentType<Object>)IdentifierArgument.id()).suggests(RandomCommand::suggestRandomSequence).requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(context -> randomSample(context.getSource(), RangeArgument.Ints.getRange(context, "range"), IdentifierArgument.getId(context, "sequence"), displayResult))));
    }
    
    private static CompletableFuture<Suggestions> suggestRandomSequence(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder suggestionsBuilder) {
        final List<String> list = (List<String>)Lists.newArrayList();
        context.getSource().getLevel().getRandomSequences().forAllSequences((identifier, randomSequence) -> list.add(identifier.toString()));
        return SharedSuggestionProvider.suggest(list, suggestionsBuilder);
    }
    
    private static int randomSample(final CommandSourceStack source, final MinMaxBounds.Ints range, final Identifier sequence, final boolean displayResult) throws CommandSyntaxException {
        RandomSource randomSequence;
        if (sequence != null) {
            randomSequence = source.getLevel().getRandomSequence(sequence);
        }
        else {
            randomSequence = source.getLevel().getRandom();
        }
        final int i = range.min().orElse(Integer.MIN_VALUE);
        final int i2 = range.max().orElse(Integer.MAX_VALUE);
        final long l = i2 - (long)i;
        if (l == 0L) {
            throw RandomCommand.ERROR_RANGE_TOO_SMALL.create();
        }
        if (l >= 2147483647L) {
            throw RandomCommand.ERROR_RANGE_TOO_LARGE.create();
        }
        final int i3 = Mth.randomBetweenInclusive(randomSequence, i, i2);
        if (displayResult) {
            source.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("commands.random.roll", source.getDisplayName(), i3, i, i2), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.random.sample.success", i2), false);
        }
        return i3;
    }
    
    private static int resetSequence(final CommandSourceStack source, final Identifier sequence) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        level.getRandomSequences().reset(sequence, level.getSeed());
        source.sendSuccess(() -> Component.translatable("commands.random.reset.success", Component.translationArg(sequence)), false);
        return 1;
    }
    
    private static int resetSequence(final CommandSourceStack source, final Identifier sequence, final int seed, final boolean includeWorldSeed, final boolean includeSequenceId) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        level.getRandomSequences().reset(sequence, level.getSeed(), seed, includeWorldSeed, includeSequenceId);
        source.sendSuccess(() -> Component.translatable("commands.random.reset.success", Component.translationArg(sequence)), false);
        return 1;
    }
    
    private static int resetAllSequences(final CommandSourceStack source) {
        final int i = source.getLevel().getRandomSequences().clear();
        source.sendSuccess(() -> Component.translatable("commands.random.reset.all.success", i), false);
        return i;
    }
    
    private static int resetAllSequencesAndSetNewDefaults(final CommandSourceStack source, final int seed, final boolean includeWorldSeed, final boolean includeSequenceId) {
        final RandomSequences randomSequences = source.getLevel().getRandomSequences();
        randomSequences.setSeedDefaults(seed, includeWorldSeed, includeSequenceId);
        final int i = randomSequences.clear();
        source.sendSuccess(() -> Component.translatable("commands.random.reset.all.success", i), false);
        return i;
    }
    
    static {
        ERROR_RANGE_TOO_LARGE = new SimpleCommandExceptionType(Component.translatable("commands.random.error.range_too_large"));
        ERROR_RANGE_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("commands.random.error.range_too_small"));
    }
}
